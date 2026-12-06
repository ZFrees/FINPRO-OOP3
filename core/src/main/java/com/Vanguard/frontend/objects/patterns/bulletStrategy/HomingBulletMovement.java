package com.Vanguard.frontend.objects.patterns.bulletStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.enemies.Enemy;

import java.util.List;

public class HomingBulletMovement implements BulletMovementPattern {
    private final List<GameObject> entities;
    private final float baseSpeed;
    private final float turnRateDegrees;
    private float homingDelay = 0f;
    private float homingDuration;
    private boolean enemiesOnly = true;   // true: hanya Enemy yang bisa dikenai (rudal player); false: objek aktif apa pun (peluru musuh -> player)

    public HomingBulletMovement(List<GameObject> entities, float baseSpeed, float turnRateDegrees, float homingDuration) {
        this.entities = entities;
        this.baseSpeed = baseSpeed;
        this.turnRateDegrees = turnRateDegrees;
        this.homingDuration = homingDuration;
    }

    public HomingBulletMovement(List<GameObject> entities, float baseSpeed) {
        this(entities, baseSpeed, 260f, 3.0f);
    }

    public HomingBulletMovement withDelay(float seconds)    { this.homingDelay = seconds; return this; }
    public HomingBulletMovement withDuration(float seconds) { this.homingDuration = seconds; return this; }

    /** Untuk peluru musuh: daftar target (mis. player) boleh berisi objek apa pun, bukan hanya Enemy. */
    public HomingBulletMovement targetAnyObject() { this.enemiesOnly = false; return this; }

    @Override
    public void move(Bullet bullet, float delta) {
        if (bullet == null) return;

        float currentAngle = bullet.getAngle();
        float t = bullet.getStateTime();

        if (entities != null && t >= homingDelay && t <= homingDelay + homingDuration) {
            float bx = bullet.getX() + bullet.getWidth() / 2f;    // bullet center
            float by = bullet.getY() + bullet.getHeight() / 2f;

            GameObject target = findNearest(bx, by);
            if (target != null) {
                float tx = target.getX() + target.getWidth() / 2f;
                float ty = target.getY() + target.getHeight() / 2f;
                float desiredAngle = (float) Math.toDegrees(Math.atan2(ty - by, tx - bx));

                float diff = normalizeAngle(desiredAngle - currentAngle);
                float maxTurn = turnRateDegrees * delta;
                if (Math.abs(diff) <= maxTurn) {
                    currentAngle = desiredAngle;
                } else {
                    currentAngle += Math.signum(diff) * maxTurn;
                }
                bullet.setAngle(currentAngle);
            }
        }

        float rad = (float) Math.toRadians(currentAngle);
        float speed = (bullet.getSpeed() > 0f) ? bullet.getSpeed() : baseSpeed;
        bullet.setX(bullet.getX() + (float) Math.cos(rad) * speed * delta);
        bullet.setY(bullet.getY() + (float) Math.sin(rad) * speed * delta);
    }

    private GameObject findNearest(float x, float y) {
        GameObject nearest = null;
        float minDistSq = Float.MAX_VALUE;
        for (GameObject obj : entities) {
            if (obj == null || !obj.isActive()) continue;
            if (enemiesOnly && !(obj instanceof Enemy enemy && !enemy.isDestroyed() && enemy.isDamageable())) continue;
            float dx = obj.getX() + obj.getWidth() / 2f - x;
            float dy = obj.getY() + obj.getHeight() / 2f - y;
            float d = dx * dx + dy * dy;
            if (d < minDistSq) { minDistSq = d; nearest = obj; }
        }
        return nearest;
    }

    private static float normalizeAngle(float angle) {
        while (angle > 180f) angle -= 360f;
        while (angle < -180f) angle += 360f;
        return angle;
    }
}
