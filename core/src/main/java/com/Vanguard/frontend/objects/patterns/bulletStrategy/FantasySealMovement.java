package com.Vanguard.frontend.objects.patterns.bulletStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.enemies.Enemy;

import java.util.List;

public class FantasySealMovement implements BulletMovementPattern {
    private final List<GameObject> entities;
    private final float driftDuration;
    private final float lockSpeed;
    private final float turnRateDegrees;
    private float elapsedTime = 0f;

    public FantasySealMovement(List<GameObject> entities, float driftDuration, float lockSpeed, float turnRateDegrees) {
        this.entities = entities;
        this.driftDuration = driftDuration;
        this.lockSpeed = lockSpeed;
        this.turnRateDegrees = turnRateDegrees;
    }

    public FantasySealMovement(List<GameObject> entities, float lockSpeed) {
        this(entities, 0.22f, lockSpeed, 340f);
    }

    @Override
    public void move(Bullet bullet, float delta) {
        if (bullet == null) return;
        elapsedTime += delta;

        float currentAngle = bullet.getAngle();
        float currentSpeed = (bullet.getSpeed() > 0f) ? bullet.getSpeed() : lockSpeed;

        if (elapsedTime > driftDuration) {
            currentSpeed = lockSpeed;
            bullet.setSpeed(lockSpeed);

            if (entities != null) {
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
        }

        float rad = (float) Math.toRadians(currentAngle);
        bullet.setX(bullet.getX() + (float) Math.cos(rad) * currentSpeed * delta);
        bullet.setY(bullet.getY() + (float) Math.sin(rad) * currentSpeed * delta);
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
