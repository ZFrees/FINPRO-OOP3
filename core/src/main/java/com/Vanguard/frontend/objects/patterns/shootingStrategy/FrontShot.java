package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;

public class FrontShot implements ShootingPattern {
    private float speed;
    private int damage;
    private String spriteKey;
    private float angleOffset = 0f;
    private BulletMovementPattern bulletMovementPattern;

    public FrontShot(float speed, int damage, String spriteKey) {
        this.speed = speed;
        this.damage = damage;
        this.spriteKey = spriteKey;
    }

    public FrontShot(float speed, int damage) {
        this(speed, damage, null);
    }

    public FrontShot(float speed) {
        this(speed, 10, null);
    }

    public FrontShot withAngleOffset(float angleOffsetDegrees) {
        this.angleOffset = angleOffsetDegrees;
        return this;
    }

    public FrontShot withBulletMovement(BulletMovementPattern pattern) {
        this.bulletMovementPattern = pattern;
        return this;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (bulletManager == null) return;

        float angleDeg = (isPlayer ? 90f : 270f) + angleOffset;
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

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public String getSpriteKey() { return spriteKey; }
    public void setSpriteKey(String spriteKey) { this.spriteKey = spriteKey; }
}
