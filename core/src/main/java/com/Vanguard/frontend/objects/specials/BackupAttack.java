package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.effects.SummonAnimation;
import com.Vanguard.frontend.objects.effects.SummonTextures;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

/**
 * Third special: a red support plane is summoned next to the player and stays for
 * ACTIVE_TIME seconds, shooting homing missiles at the nearest enemy in range. When its time
 * is up it flies off the top of the screen and despawns once it is out of view.
 *
 * Life cycle:  SUMMONING (magic circle) -> ACTIVE (follows the player, fires) -> LEAVING -> DONE
 *
 * The plane also leaves early if the player is destroyed. Missiles that are already in flight
 * when the plane despawns keep homing until they hit something, time out or leave the screen,
 * and the attack only reports isFinished() after the last one is gone.
 *
 * Like MissileAttack, this class does not apply damage by itself: GameScreen checks
 * getMissiles() against the enemies and calls Missile.destroy() on a hit.
 */
public class BackupAttack implements SpecialAttack {
    private enum State { SUMMONING, ACTIVE, LEAVING, DONE }

    // ---- plane ----
    public static final float ACTIVE_TIME = 30f;        // seconds the plane stays after it has materialized
    private static final float STATION_OFFSET_X = 55f;  // how far beside the player centre it flies
    private static final float STATION_OFFSET_Y = 10f;  // and how far above the player centre
    private static final float FOLLOW_RATE = 4f;        // higher = sticks to its station more tightly
    private static final float EDGE_MARGIN = 20f;       // keeps the plane inside the screen while active
    private static final float LEAVE_START_SPEED = 80f; // px/s when it starts to leave
    private static final float LEAVE_ACCELERATION = 700f;

    // ---- missiles ----
    private static final float RANGE = 320f;            // px from the plane (or missile) it looks for targets
    private static final float FIRE_INTERVAL = 0.5f;    // seconds between two launches
    private static final float LAUNCH_ANGLE_OFFSET = 50f; // degrees off straight-up; alternates left/right
    private static final float MISSILE_START_SPEED = 200f;
    private static final float MISSILE_ACCELERATION = 700f;
    private static final float MISSILE_MAX_SPEED = 450f;
    private static final float MISSILE_TURN_RATE = 400f; // max degrees per second it can steer
    private static final float MISSILE_LIFETIME = 3f;   // self-destructs so a missed one cannot circle forever
    private static final float MISSILE_SCALE = 0.6f;    // backup.png is drawn at this fraction of its size
    private static final float MISSILE_HIT_SIZE = 10f;  // side of the square hitbox, px

    public static class Missile {
        private final Rectangle bounds = new Rectangle(0f, 0f, MISSILE_HIT_SIZE, MISSILE_HIT_SIZE);
        private float x, y;                 // centre
        private float angle;                // heading in degrees, 90 = straight up
        private float speed = MISSILE_START_SPEED;
        private float age = 0f;
        private Enemy target;
        private boolean active = true;

        private Missile(float x, float y, float angle, Enemy target) {
            this.x = x;
            this.y = y;
            this.angle = angle;
            this.target = target;
            syncBounds();
        }

        private void syncBounds() { bounds.setCenter(x, y); }

        /** True while the missile can still hit something. */
        public boolean isFlying() { return active; }
        public Rectangle getBounds() { return bounds; }
        public void destroy() { active = false; }
    }

    private final SpriteBatch batch;
    private final Texture planeTexture;
    private final Texture missileTexture;
    private final int damage;
    private final Supplier<? extends GameObject> anchor;                        // what the plane follows
    private final Supplier<? extends Collection<? extends Enemy>> targets;      // what it may shoot
    private final SummonAnimation summon;
    private final List<Missile> missiles = new ArrayList<>();

    private State state = State.SUMMONING;
    private float planeX, planeY;           // plane centre
    private float stationX, stationY;       // where the plane wants to be (see computeStation)
    private float timer = 0f;               // seconds spent in ACTIVE
    private float fireTimer = FIRE_INTERVAL; // ready to fire as soon as a target shows up
    private float leaveSpeed = LEAVE_START_SPEED;
    private int side = 1;                   // +1 = right of the player, -1 = left
    private boolean launchRight = true;     // which wing the next missile leaves from

    public BackupAttack(int damage, SpriteBatch batch, Texture planeTexture, Texture missileTexture,
                        SummonTextures summonTextures, float originX, float originY,
                        Supplier<? extends GameObject> anchor,
                        Supplier<? extends Collection<? extends Enemy>> targets) {
        this.damage = damage;
        this.batch = batch;
        this.planeTexture = planeTexture;
        this.missileTexture = missileTexture;
        this.anchor = anchor;
        this.targets = targets;

        // appear at the player's station (the firing point is only a fallback if there is no anchor)
        this.planeX = originX + STATION_OFFSET_X;
        this.planeY = originY;
        if (computeStation()) {
            planeX = stationX;
            planeY = stationY;
        }

        summon = new SummonAnimation(summonTextures).setColor(Color.RED).setTimes(0.5f, 0.4f);
        summon.start(planeX, planeY, Math.max(planeTexture.getWidth(), planeTexture.getHeight()));
    }

    // ------------------------------------------------------------------ update

    @Override
    public void update(float delta) {
        switch (state) {
            case SUMMONING:
                summon.update(delta);
                followStation(delta);
                if (summon.isFinished()) state = State.ACTIVE;
                break;
            case ACTIVE:
                followStation(delta);
                timer += delta;
                fireTimer += delta;
                if (fireTimer >= FIRE_INTERVAL && tryFire()) fireTimer = 0f;
                if (timer >= ACTIVE_TIME || isAnchorGone()) state = State.LEAVING;
                break;
            case LEAVING:
                leaveSpeed += LEAVE_ACCELERATION * delta;
                planeY += leaveSpeed * delta;
                if (planeY - planeTexture.getHeight() / 2f > Gdx.graphics.getHeight()) state = State.DONE;
                break;
            case DONE:
                break;
        }

        updateMissiles(delta);
    }

    private boolean isAnchorGone() {
        GameObject a = anchor.get();
        return a == null || a.isDestroyed();
    }

    /** Eases the plane toward its station, so it trails the player a little instead of being glued to it. */
    private void followStation(float delta) {
        if (!computeStation()) return;
        float k = 1f - (float) Math.exp(-FOLLOW_RATE * delta);
        planeX += (stationX - planeX) * k;
        planeY += (stationY - planeY) * k;
        planeX = MathUtils.clamp(planeX, EDGE_MARGIN, Gdx.graphics.getWidth() - EDGE_MARGIN);
        planeY = MathUtils.clamp(planeY, EDGE_MARGIN, Gdx.graphics.getHeight() - EDGE_MARGIN);
    }

    /**
     * Works out where the plane wants to be: beside the player, on the other side when the
     * player is near a screen edge (with some hysteresis so it does not flicker between sides).
     * Stores it in stationX/stationY. Returns false if there is nothing to follow.
     */
    private boolean computeStation() {
        GameObject a = anchor.get();
        if (a == null) return false;
        float cx = a.getX() + a.getWidth() / 2f;
        float cy = a.getY() + a.getHeight() / 2f;

        float screenW = Gdx.graphics.getWidth();
        if (side > 0 && cx + STATION_OFFSET_X > screenW - EDGE_MARGIN) side = -1;
        else if (side < 0 && cx - STATION_OFFSET_X < EDGE_MARGIN) side = 1;

        stationX = cx + side * STATION_OFFSET_X;
        stationY = cy + STATION_OFFSET_Y;
        return true;
    }

    // ------------------------------------------------------------------ missiles

    private boolean tryFire() {
        Enemy target = findTarget(planeX, planeY);
        if (target == null) return false;

        float wing = planeTexture.getWidth() / 2f;
        float sign = launchRight ? 1f : -1f;
        launchRight = !launchRight;
        float angle = 90f - sign * LAUNCH_ANGLE_OFFSET;   // peels away from the wing, then curves in
        missiles.add(new Missile(planeX + sign * wing, planeY, angle, target));
        return true;
    }

    private void updateMissiles(float delta) {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();

        Iterator<Missile> it = missiles.iterator();
        while (it.hasNext()) {
            Missile m = it.next();
            if (!m.active) { it.remove(); continue; }

            m.age += delta;
            if (m.age >= MISSILE_LIFETIME) { it.remove(); continue; }

            // lost its target (killed by something else)? pick a new one nearby
            if (m.target == null || !isValidTarget(m.target)) m.target = findTarget(m.x, m.y);

            if (m.target != null) {
                float tx = m.target.getX() + m.target.getWidth() / 2f;
                float ty = m.target.getY() + m.target.getHeight() / 2f;
                float wanted = MathUtils.atan2(ty - m.y, tx - m.x) * MathUtils.radiansToDegrees;
                float diff = angleDifference(wanted, m.angle);
                float maxTurn = MISSILE_TURN_RATE * delta;
                m.angle += MathUtils.clamp(diff, -maxTurn, maxTurn);
            }

            m.speed = Math.min(MISSILE_MAX_SPEED, m.speed + MISSILE_ACCELERATION * delta);
            m.x += MathUtils.cosDeg(m.angle) * m.speed * delta;
            m.y += MathUtils.sinDeg(m.angle) * m.speed * delta;
            m.syncBounds();

            if (m.x < -20f || m.x > screenW + 20f || m.y < -20f || m.y > screenH + 20f) it.remove();
        }
    }

    /** Nearest enemy within RANGE of (x, y) that can currently be hit, or null. */
    private Enemy findTarget(float x, float y) {
        Enemy best = null;
        float bestDist2 = RANGE * RANGE;
        for (Enemy e : targets.get()) {
            if (!isValidTarget(e)) continue;
            float dx = e.getX() + e.getWidth() / 2f - x;
            float dy = e.getY() + e.getHeight() / 2f - y;
            float d2 = dx * dx + dy * dy;
            if (d2 <= bestDist2) {
                bestDist2 = d2;
                best = e;
            }
        }
        return best;
    }

    /** Alive, finished summoning (it cannot be damaged before that) and centred on screen. */
    private boolean isValidTarget(Enemy e) {
        if (e.isDestroyed() || e.isSummoning()) return false;
        float cx = e.getX() + e.getWidth() / 2f;
        float cy = e.getY() + e.getHeight() / 2f;
        return cx >= 0f && cx <= Gdx.graphics.getWidth() && cy >= 0f && cy <= Gdx.graphics.getHeight();
    }

    /** Shortest signed angle from "from" to "to", in degrees (-180..180]. */
    private static float angleDifference(float to, float from) {
        float d = (to - from) % 360f;
        if (d > 180f) d -= 360f;
        else if (d <= -180f) d += 360f;
        return d;
    }

    // ------------------------------------------------------------------ render

    @Override
    public void render() {
        if (state == State.SUMMONING) summon.renderBack(batch);

        if (state != State.DONE) drawPlane();

        if (state == State.SUMMONING) summon.renderFront(batch);

        float w = missileTexture.getWidth() * MISSILE_SCALE;
        float h = missileTexture.getHeight() * MISSILE_SCALE;
        for (Missile m : missiles) {
            if (!m.active) continue;
            // backup.png points up, so heading 90 degrees means no rotation
            batch.draw(missileTexture, m.x - w / 2f, m.y - h / 2f, w / 2f, h / 2f, w, h,
                1f, 1f, m.angle - 90f,
                0, 0, missileTexture.getWidth(), missileTexture.getHeight(), false, false);
        }
    }

    private void drawPlane() {
        float w = planeTexture.getWidth();
        float h = planeTexture.getHeight();
        float alpha = (state == State.SUMMONING) ? summon.getEnemyAlpha() : 1f;
        float scale = (state == State.SUMMONING) ? summon.getEnemyScale() : 1f;
        if (alpha <= 0f) return;

        float prevColor = batch.getPackedColor();
        batch.setColor(1f, 1f, 1f, alpha);
        batch.draw(planeTexture, planeX - w / 2f, planeY - h / 2f, w / 2f, h / 2f, w, h,
            scale, scale, 0f,
            0, 0, planeTexture.getWidth(), planeTexture.getHeight(), false, false);
        batch.setPackedColor(prevColor);
    }

    // ------------------------------------------------------------------ SpecialAttack / GameScreen

    @Override
    public boolean isFinished() {
        return state == State.DONE && missiles.isEmpty();
    }

    public List<Missile> getMissiles() { return missiles; }
    public int getDamage() { return damage; }
}
