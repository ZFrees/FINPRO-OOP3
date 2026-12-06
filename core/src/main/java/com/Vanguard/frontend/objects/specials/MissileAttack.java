package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 30 missiles launched from just below the bottom edge. Each one gets a random
 * horizontal position and a random launch time (0 to 0.3 s), so they come up one by one at
 * uneven spacing instead of as a single wall. They fly straight up and accelerate.
 */
public class MissileAttack implements SpecialAttack {
    public static final int DEFAULT_MISSILE_COUNT = 300;
    private static final float DEFAULT_LAUNCH_WINDOW = 15.0f;  // detik: tiap misil diluncurkan di waktu acak 0..window
    private static final float HOMING_TURN_RATE = 360f;        // derajat/detik (level 3)
    private static final float START_SPEED = 250f;    // px/s at launch
    private static final float ACCELERATION = 900f;   // px/s^2
    private static final float MAX_SPEED = 900f;      // px/s
    private static final float SIDE_MARGIN = 20f;
    private static final float FALLBACK_WIDTH = 8f;   // dipakai bila aset missile.png tidak ada
    private static final float FALLBACK_HEIGHT = 24f;

    public static class Missile {
        private final Rectangle bounds;
        private final float launchDelay;
        private float speed = START_SPEED;
        private float angle = 90f;   // derajat; 90 = lurus ke atas
        private boolean launched = false;
        private boolean active = true;

        private Missile(float x, float width, float height, float launchDelay) {
            this.bounds = new Rectangle(x, -height, width, height);   // waits just below the screen
            this.launchDelay = launchDelay;
        }

        /** True while the missile is on screen and can still hit something. */
        public boolean isFlying() { return launched && active; }
        public Rectangle getBounds() { return bounds; }
        public void destroy() { active = false; }
    }

    private final TextureRegion region;
    private final int damage;
    private final List<Missile> missiles;
    private final boolean homing;
    private List<GameObject> latestEntities = java.util.Collections.emptyList();
    private final float screenWidth;
    private final Rectangle enemyBounds = new Rectangle();
    private final float screenHeight;
    private float timer = 0f;

    public MissileAttack(int damage, TextureRegion region) {
        this(damage, region, DEFAULT_MISSILE_COUNT, DEFAULT_LAUNCH_WINDOW, false);
    }

    public MissileAttack(int damage, TextureRegion region, int missileCount, float launchWindow, boolean homing) {
        this.damage = damage;
        this.homing = homing;
        this.missiles = new ArrayList<>(missileCount);
        this.region = region;

        float w = (region != null) ? region.getRegionWidth() : FALLBACK_WIDTH;
        float h = (region != null) ? region.getRegionHeight() : FALLBACK_HEIGHT;
        float screenW = (Gdx.graphics != null) ? Gdx.graphics.getWidth() : 640f;
        this.screenHeight = (Gdx.graphics != null) ? Gdx.graphics.getHeight() : 480f;
        this.screenWidth = screenW;
        float usable = Math.max(1f, screenW - 2 * SIDE_MARGIN - w);

        Random random = new Random();
        for (int i = 0; i < missileCount; i++) {
            float x = SIDE_MARGIN + random.nextFloat() * usable;      // random spot along the bottom
            float delay = random.nextFloat() * launchWindow;         // random launch time
            missiles.add(new Missile(x, w, h, delay));
        }
    }

    @Override
    public void update(float delta) {
        timer += delta;

        for (Missile m : missiles) {
            if (!m.active) continue;

            if (!m.launched) {
                if (timer >= m.launchDelay) m.launched = true;
                else continue;
            }

            m.speed = Math.min(MAX_SPEED, m.speed + ACCELERATION * delta);
            if (homing) steerToNearestEnemy(m, delta);
            float rad = (float) Math.toRadians(m.angle);
            m.bounds.x += (float) Math.cos(rad) * m.speed * delta;
            m.bounds.y += (float) Math.sin(rad) * m.speed * delta;
            if (m.bounds.y > screenHeight || m.bounds.x < -m.bounds.width * 2f
                || m.bounds.x > screenWidth + m.bounds.width * 2f) {
                m.active = false;   // keluar layar
            }
        }
    }

    /** Level 3: misil membelok menuju musuh terdekat yang ada di layar. */
    private void steerToNearestEnemy(Missile m, float delta) {
        float mx = m.bounds.x + m.bounds.width / 2f;
        float my = m.bounds.y + m.bounds.height / 2f;
        Enemy nearest = null;
        float best = Float.MAX_VALUE;
        for (GameObject entity : latestEntities) {
            if (!(entity instanceof Enemy enemy) || enemy.isDestroyed() || enemy.isSummoning()
                || !enemy.isDamageable()) continue;
            float ex = enemy.getX() + enemy.getWidth() / 2f;
            float ey = enemy.getY() + enemy.getHeight() / 2f;
            if (ey < 0f || ey > screenHeight || ex < 0f || ex > screenWidth) continue;
            float d = (ex - mx) * (ex - mx) + (ey - my) * (ey - my);
            if (d < best) { best = d; nearest = enemy; }
        }
        if (nearest == null) return;   // tidak ada target: lurus saja
        float tx = nearest.getX() + nearest.getWidth() / 2f;
        float ty = nearest.getY() + nearest.getHeight() / 2f;
        float desired = (float) Math.toDegrees(Math.atan2(ty - my, tx - mx));
        float diff = ((desired - m.angle + 540f) % 360f) - 180f;   // -180..180
        float maxTurn = HOMING_TURN_RATE * delta;
        m.angle += Math.max(-maxTurn, Math.min(maxTurn, diff));
    }

    @Override
    public void render(SpriteBatch batch) {
        if (batch == null || region == null) return;
        for (Missile m : missiles) {
            if (!m.isFlying()) continue;
            float w = region.getRegionWidth();
            float h = region.getRegionHeight();
            batch.draw(region, m.bounds.x, m.bounds.y, w / 2f, h / 2f, w, h, 1f, 1f, m.angle - 90f);
        }
    }

    @Override
    public void checkHits(List<GameObject> entities, Player owner) {
        if (entities == null) return;
        latestEntities = entities;
        for (Missile m : missiles) {
            if (!m.isFlying()) continue;
            for (GameObject entity : entities) {
                if (!(entity instanceof Enemy enemy) || enemy.isDestroyed() || enemy.isSummoning()) continue;
                enemyBounds.set(enemy.getX(), enemy.getY(), enemy.getWidth(), enemy.getHeight());
                if (m.getBounds().overlaps(enemyBounds)) {
                    // misil menembus ItemBox dsb. yang tidak bisa dirusak, tapi tetap hancur saat kena
                    if (enemy.isDamageable() && enemy.takeDamage(damage) && owner != null) {
                        owner.addScore(enemy.getScoreValue());
                    }
                    m.destroy();
                    break;
                }
            }
        }
    }

    @Override
    public boolean isFinished() {
        for (Missile m : missiles) {
            if (m.active) return false;
        }
        return true;
    }

    public List<Missile> getMissiles() { return missiles; }
    public int getDamage() { return damage; }
}
