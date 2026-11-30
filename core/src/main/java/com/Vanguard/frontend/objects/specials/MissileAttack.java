package com.Vanguard.frontend.objects.specials;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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
    public static final int MISSILE_COUNT = 100;

    private static final float LAUNCH_WINDOW = 1.5f;  // every missile launches at a random moment in 0..0.3 s
    private static final float START_SPEED = 250f;    // px/s at launch
    private static final float ACCELERATION = 900f;   // px/s^2
    private static final float MAX_SPEED = 900f;      // px/s
    private static final float SIDE_MARGIN = 20f;

    public static class Missile {
        private final Rectangle bounds;
        private final float launchDelay;
        private float speed = START_SPEED;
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

    private final SpriteBatch batch;
    private final Texture texture;
    private final int damage;
    private final List<Missile> missiles = new ArrayList<>(MISSILE_COUNT);
    private float timer = 0f;

    public MissileAttack(int damage, SpriteBatch batch, Texture texture) {
        this.damage = damage;
        this.batch = batch;
        this.texture = texture;

        float w = texture.getWidth();
        float h = texture.getHeight();
        float usable = Gdx.graphics.getWidth() - 2 * SIDE_MARGIN - w;

        Random random = new Random();
        for (int i = 0; i < MISSILE_COUNT; i++) {
            float x = SIDE_MARGIN + random.nextFloat() * usable;      // random spot along the bottom
            float delay = random.nextFloat() * LAUNCH_WINDOW;         // random launch time
            missiles.add(new Missile(x, w, h, delay));
        }
    }

    @Override
    public void update(float delta) {
        timer += delta;
        float screenH = Gdx.graphics.getHeight();

        for (Missile m : missiles) {
            if (!m.active) continue;

            if (!m.launched) {
                if (timer >= m.launchDelay) m.launched = true;
                else continue;
            }

            m.speed = Math.min(MAX_SPEED, m.speed + ACCELERATION * delta);
            m.bounds.y += m.speed * delta;
            if (m.bounds.y > screenH) m.active = false;   // left the top of the screen
        }
    }

    @Override
    public void render() {
        for (Missile m : missiles) {
            if (m.isFlying()) batch.draw(texture, m.bounds.x, m.bounds.y);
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
