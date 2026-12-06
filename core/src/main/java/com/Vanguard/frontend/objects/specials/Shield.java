package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.systems.AssetManager;
import com.Vanguard.frontend.systems.BulletManager;
import com.Vanguard.frontend.systems.ObjectFactory;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

public class Shield {
    private static final float BASE_DURATION = 6.0f;
    private static final float LV2_DURATION_MULT = 1.35f; // +35% durasi (8.1 detik)
    private static final float PARRY_SPEED = 760f;
    private static final int PARRY_MIN_DAMAGE = 35;

    private final Player owner;
    private final int level;
    private final float duration;
    private float remainingTime;
    private float animTime = 0f;

    private final Circle shieldCircle = new Circle();
    private final Rectangle bulletRect = new Rectangle();

    public Shield(Player owner, int level) {
        this.owner = owner;
        this.level = MathUtils.clamp(level, 1, 3);
        this.duration = (this.level >= 2) ? (BASE_DURATION * LV2_DURATION_MULT) : BASE_DURATION;
        this.remainingTime = this.duration;
    }

    public void update(float delta) {
        if (remainingTime > 0f) {
            remainingTime = Math.max(0f, remainingTime - delta);
            animTime += delta;
        }
    }

    public boolean canParry() {
        return !isFinished() && level >= 3;
    }

    public float getRadius() {
        if (owner == null) return 32f;
        return Math.max(owner.getWidth(), owner.getHeight()) * 1.15f;
    }

    /**
     * Level 3: Memantulkan peluru musuh yang menyentuh perisai ke musuh aktif terdekat.
     * Jika tidak ada musuh aktif di layar, peluru diubah menjadi item POINTS.
     */
    public void handleParryCollisions(List<GameObject> entities, BulletManager bulletManager, List<GameObject> newDrops) {
        if (!canParry() || owner == null || owner.isDestroyed() || bulletManager == null) return;

        float cx = owner.getX() + owner.getWidth() / 2f;
        float cy = owner.getY() + owner.getHeight() / 2f;
        shieldCircle.set(cx, cy, getRadius());

        List<Bullet> enemyBulletsSnapshot = new ArrayList<>(bulletManager.getActiveEnemyBullets());
        for (Bullet enemyBullet : enemyBulletsSnapshot) {
            if (enemyBullet.isDestroyed()) continue;

            bulletRect.set(enemyBullet.getX(), enemyBullet.getY(),
                Math.max(4f, enemyBullet.getWidth()), Math.max(4f, enemyBullet.getHeight()));

            if (Intersector.overlaps(shieldCircle, bulletRect)) {
                Enemy target = findNearestActiveEnemy(cx, cy, entities);
                float bx = enemyBullet.getX() + enemyBullet.getWidth() / 2f;
                float by = enemyBullet.getY() + enemyBullet.getHeight() / 2f;

                if (target != null) {
                    float tx = target.getX() + target.getWidth() / 2f;
                    float ty = target.getY() + target.getHeight() / 2f;
                    float dx = tx - bx;
                    float dy = ty - by;
                    float dist = (float) Math.hypot(dx, dy);
                    float vx = (dist > 0.001f) ? (dx / dist) * PARRY_SPEED : 0f;
                    float vy = (dist > 0.001f) ? (dy / dist) * PARRY_SPEED : PARRY_SPEED;
                    int reflectedDamage = Math.max(PARRY_MIN_DAMAGE, enemyBullet.getDamage() * 3);

                    bulletManager.spawnParriedBullet(bx, by, vx, vy, reflectedDamage);
                    enemyBullet.destroy();
                } else {
                    Item pointItem = ObjectFactory.createItem(enemyBullet.getX(), enemyBullet.getY(), ItemType.POINTS);
                    if (newDrops != null) {
                        newDrops.add(pointItem);
                    }
                    enemyBullet.destroy();
                }
            }
        }
    }

    private Enemy findNearestActiveEnemy(float cx, float cy, List<GameObject> entities) {
        if (entities == null) return null;
        Enemy nearest = null;
        float bestDistSq = Float.MAX_VALUE;
        for (GameObject obj : entities) {
            if (obj instanceof Enemy enemy && !enemy.isDestroyed() && enemy.isDamageable() && !enemy.isSummoning()) {
                float ex = enemy.getX() + enemy.getWidth() / 2f;
                float ey = enemy.getY() + enemy.getHeight() / 2f;
                float distSq = (ex - cx) * (ex - cx) + (ey - cy) * (ey - cy);
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    nearest = enemy;
                }
            }
        }
        return nearest;
    }

    public void render(SpriteBatch targetBatch) {
        if (targetBatch == null || isFinished() || owner == null || owner.isDestroyed()) return;

        AssetManager assets = AssetManager.getInstance();
        Animation<TextureRegion> startAnim = assets.getAnimation("player_shield_start");
        Animation<TextureRegion> loopAnim = assets.getAnimation("player_shield_loop");
        Animation<TextureRegion> breakAnim = assets.getAnimation("player_shield_break");

        TextureRegion shieldFrame = null;
        float breakDuration = (breakAnim != null) ? breakAnim.getAnimationDuration() : 0.4f;

        if (breakAnim != null && remainingTime <= breakDuration) {
            float breakElapsed = Math.max(0f, breakDuration - remainingTime);
            shieldFrame = breakAnim.getKeyFrame(breakElapsed, false);
        } else if (startAnim != null && !startAnim.isAnimationFinished(animTime)) {
            shieldFrame = startAnim.getKeyFrame(animTime, false);
        } else if (loopAnim != null) {
            float loopTime = (startAnim != null)
                ? Math.max(0f, animTime - startAnim.getAnimationDuration())
                : animTime;
            shieldFrame = loopAnim.getKeyFrame(loopTime, true);
        }

        if (shieldFrame != null) {
            float cx = owner.getX() + owner.getWidth() / 2f;
            float cy = owner.getY() + owner.getHeight() / 2f;
            float drawSize = Math.max(owner.getWidth(), owner.getHeight()) * (level >= 3 ? 2.35f : 2.1f);

            float prevColor = targetBatch.getPackedColor();
            if (level >= 3) {
                // Sedikit kilau cyan-emas untuk menandakan mode Parry aktif
                targetBatch.setColor(0.75f, 1.0f, 1.0f, 1.0f);
            }
            targetBatch.draw(shieldFrame, cx - drawSize / 2f, cy - drawSize / 2f, drawSize, drawSize);
            targetBatch.setPackedColor(prevColor);
        }
    }

    public boolean isFinished() {
        return remainingTime <= 0f || owner == null || owner.isDestroyed();
    }

    public int getLevel() {
        return level;
    }

    public float getRemainingTime() {
        return remainingTime;
    }

    public void restoreRemainingTime(float savedRemaining) {
        this.remainingTime = MathUtils.clamp(savedRemaining, 0f, duration);
    }
}
