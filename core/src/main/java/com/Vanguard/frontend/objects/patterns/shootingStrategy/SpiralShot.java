package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;

public class SpiralShot implements ShootingPattern {
    private float speed;
    private int damage;
    private float currentAngle;
    private float angleIncrement;
    private int arms;
    private String spriteKey;
    private BulletMovementPattern bulletMovementPattern;

    public SpiralShot(float speed, int damage, float initialAngle, float angleIncrement, int arms, String spriteKey) {
        this.speed = speed;
        this.damage = damage;
        this.currentAngle = initialAngle;
        this.angleIncrement = angleIncrement;
        this.arms = Math.max(1, arms);
        this.spriteKey = spriteKey;
    }

    public SpiralShot(float speed, int damage, float angleIncrement, int arms) {
        this(speed, damage, 270f, angleIncrement, arms, null);
    }

    public SpiralShot(float speed, int damage, float angleIncrement) {
        this(speed, damage, 270f, angleIncrement, 1, null);
    }

    public SpiralShot withBulletMovement(BulletMovementPattern pattern) {
        this.bulletMovementPattern = pattern;
        return this;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (bulletManager == null) return;

        float armStep = 360f / arms;
        for (int i = 0; i < arms; i++) {
            float angleDeg = currentAngle + i * armStep;
            float rad = (float) Math.toRadians(angleDeg);
            float vx = (float) Math.cos(rad) * speed;
            float vy = (float) Math.sin(rad) * speed;

            Bullet bullet = isPlayer
                ? bulletManager.spawnPlayerBullet(originX, originY, vx, vy, damage, (BulletType) null, spriteKey)
                : bulletManager.spawnEnemyBullet(originX, originY, vx, vy, damage, (BulletType) null, spriteKey);

            if (bullet != null) {
                bullet.setAngle(angleDeg);
                bullet.setSpeed(speed);
                if (bulletMovementPattern != null) {
                    bullet.setMovementPattern(bulletMovementPattern);
                }
            }
        }

        currentAngle = (currentAngle + angleIncrement) % 360f;
    }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public float getCurrentAngle() { return currentAngle; }
    public void setCurrentAngle(float currentAngle) { this.currentAngle = currentAngle; }
    public float getAngleIncrement() { return angleIncrement; }
    public void setAngleIncrement(float angleIncrement) { this.angleIncrement = angleIncrement; }
    public int getArms() { return arms; }
    public void setArms(int arms) { this.arms = Math.max(1, arms); }
}
