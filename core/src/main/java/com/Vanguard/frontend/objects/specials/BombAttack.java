package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

/** A bomb that flies up for a short fuse, then explodes and damages every enemy inside the blast. */
public class BombAttack implements SpecialAttack {
    private enum State { FLYING, EXPLODING, DONE }

    private static final float EXPLOSION_TIME = 0.6f;        // seconds the explosion lasts
    private static final float EXPLOSION_START_SCALE = 0.3f; // 135 px * 0.3 = ~40 px

    private final float fuseTime;          // seconds flying before it explodes
    private final float explosionEndScale; // final blast scale (135 px * scale)
    private final int damage;
    private final float speed;
    private float x;
    private float y;

    private final TextureRegion projectileRegion;
    private final TextureRegion explosionRegion;
    private final Circle explosionBounds = new Circle();
    private final Rectangle enemyBounds = new Rectangle();

    private State state = State.FLYING;
    private float timer = 0f;
    private float explosionX;   // center of the explosion
    private float explosionY;

    public BombAttack(int damage, float speed, float x, float y,
                      TextureRegion projectileRegion, TextureRegion explosionRegion) {
        this(damage, speed, x, y, projectileRegion, explosionRegion, 1.5f, 7.0f);
    }

    public BombAttack(int damage, float speed, float x, float y,
                      TextureRegion projectileRegion, TextureRegion explosionRegion,
                      float fuseTime, float explosionEndScale) {
        this.fuseTime = fuseTime;
        this.explosionEndScale = explosionEndScale;
        this.damage = damage;
        this.speed = speed;
        this.projectileRegion = projectileRegion;
        this.explosionRegion = explosionRegion;

        float w = (projectileRegion != null) ? projectileRegion.getRegionWidth() : 16f;
        this.x = x - (w / 2f);
        this.y = y;
    }

    @Override
    public void update(float delta) {
        timer += delta;

        switch (state) {
            case FLYING:
                y += speed * delta;
                if (timer >= fuseTime) {
                    // explode from the middle of the special, then stop drawing the projectile
                    float w = (projectileRegion != null) ? projectileRegion.getRegionWidth() : 16f;
                    float h = (projectileRegion != null) ? projectileRegion.getRegionHeight() : 16f;
                    explosionX = x + w / 2f;
                    explosionY = y + h / 2f;
                    state = State.EXPLODING;
                    timer = 0f;
                }
                break;
            case EXPLODING:
                explosionBounds.set(explosionX, explosionY, getExplosionRadius());
                if (timer >= EXPLOSION_TIME) state = State.DONE;
                break;
            case DONE:
                break;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (batch == null || state == State.DONE) return;

        if (state == State.FLYING && projectileRegion != null) {
            batch.draw(projectileRegion, x, y);
        } else if (state == State.EXPLODING && explosionRegion != null) {
            float t = Math.min(1f, timer / EXPLOSION_TIME);   // 0 -> 1
            float scale = EXPLOSION_START_SCALE + (explosionEndScale - EXPLOSION_START_SCALE) * t;
            float w = explosionRegion.getRegionWidth() * scale;
            float h = explosionRegion.getRegionHeight() * scale;

            batch.setColor(1f, 1f, 1f, 1f - t);               // fade out
            batch.draw(explosionRegion, explosionX - w / 2f, explosionY - h / 2f, w, h);
            batch.setColor(1f, 1f, 1f, 1f);                   // reset so other sprites aren't faded
        }
    }

    @Override
    public void checkHits(List<GameObject> entities, Player owner) {
        if (state != State.EXPLODING || entities == null) return;

        for (GameObject entity : entities) {
            if (entity instanceof Enemy enemy && !enemy.isDestroyed() && enemy.isDamageable()
                && !enemy.isSummoning()) {
                enemyBounds.set(enemy.getX(), enemy.getY(), enemy.getWidth(), enemy.getHeight());
                if (Intersector.overlaps(explosionBounds, enemyBounds)) {
                    if (enemy.takeDamage(damage) && owner != null) {
                        owner.addScore(enemy.getScoreValue());
                    }
                }
            }
        }
    }

    @Override
    public boolean isFinished() { return state == State.DONE; }
    public boolean isExploding() { return state == State.EXPLODING; }

    /** Current explosion radius in px. 0 when not exploding. */
    public float getExplosionRadius() {
        if (state != State.EXPLODING || explosionRegion == null) return 0f;
        float t = Math.min(1f, timer / EXPLOSION_TIME);
        float scale = EXPLOSION_START_SCALE + (explosionEndScale - EXPLOSION_START_SCALE) * t;
        return explosionRegion.getRegionWidth() * scale / 2f;
    }

    public Circle getExplosionBounds() { return explosionBounds; }
    public float getX() { return x; }
    public float getY() { return y; }
    public int getDamage() { return damage; }
}
