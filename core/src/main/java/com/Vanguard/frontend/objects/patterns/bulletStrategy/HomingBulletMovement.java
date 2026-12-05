package com.Vanguard.frontend.objects.patterns.bulletStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.enemies.Enemy;

import java.util.List;

public class HomingBulletMovement implements BulletMovementPattern {
    private final List<GameObject> entities;
    private final float baseSpeed;
    private final float turnRateDegrees;
    private final float maxHomingDuration;
    private float elapsedTime = 0f;

    public HomingBulletMovement(List<GameObject> entities, float baseSpeed, float turnRateDegrees, float maxHomingDuration) {
        this.entities = entities;
        this.baseSpeed = baseSpeed;
        this.turnRateDegrees = turnRateDegrees;
        this.maxHomingDuration = maxHomingDuration;
    }

    public HomingBulletMovement(List<GameObject> entities, float baseSpeed) {
        this(entities, baseSpeed, 260f, 3.0f);
    }

    @Override
    public void move(Bullet bullet, float delta) {
        if (bullet == null) return;
        elapsedTime += delta;

        float currentAngle = bullet.getAngle();
        if (elapsedTime <= maxHomingDuration && entities != null) {
            Enemy target = findNearestEnemy(bullet.getX(), bullet.getY());
            if (target != null) {
                float tx = target.getX() + target.getWidth() / 2f;
                float ty = target.getY() + target.getHeight() / 2f;
                float desiredAngle = (float) Math.toDegrees(Math.atan2(ty - bullet.getY(), tx - bullet.getX()));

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

    private Enemy findNearestEnemy(float x, float y) {
        Enemy nearest = null;
        float minDistSq = Float.MAX_VALUE;
        for (GameObject obj : entities) {
            if (obj instanceof Enemy enemy && !enemy.isDestroyed() && enemy.isDamageable()) {
                float ex = enemy.getX() + enemy.getWidth() / 2f;
                float ey = enemy.getY() + enemy.getHeight() / 2f;
                float dx = ex - x;
                float dy = ey - y;
                float distSq = dx * dx + dy * dy;
                if (distSq < minDistSq) {
                    minDistSq = distSq;
                    nearest = enemy;
                }
            }
        }
        return nearest;
    }

    private static float normalizeAngle(float angle) {
        while (angle > 180f) angle -= 360f;
        while (angle < -180f) angle += 360f;
        return angle;
    }
}
