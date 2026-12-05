package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;

public class SideShot implements ShootingPattern {
    private float speed;
    private int damage;
    private float sideOffset;
    private float outwardAngleDegrees;
    private String spriteKey;
    private BulletMovementPattern bulletMovementPattern;

    public SideShot(float speed, int damage, float sideOffset, float outwardAngleDegrees, String spriteKey) {
        this.speed = speed;
        this.damage = damage;
        this.sideOffset = sideOffset;
        this.outwardAngleDegrees = outwardAngleDegrees;
        this.spriteKey = spriteKey;
    }

    public SideShot(float speed, int damage, float sideOffset, float outwardAngleDegrees) {
        this(speed, damage, sideOffset, outwardAngleDegrees, null);
    }

    public SideShot(float speed, int damage) {
        this(speed, damage, 18f, 15f, null);
    }

    public SideShot withBulletMovement(BulletMovementPattern pattern) {
        this.bulletMovementPattern = pattern;
        return this;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (bulletManager == null) return;

        float baseAngle = isPlayer ? 90f : 270f;
        float leftAngle = isPlayer ? (baseAngle + outwardAngleDegrees) : (baseAngle - outwardAngleDegrees);
        float rightAngle = isPlayer ? (baseAngle - outwardAngleDegrees) : (baseAngle + outwardAngleDegrees);

        spawnFlankBullet(originX - sideOffset, originY, leftAngle, bulletManager, isPlayer);
        spawnFlankBullet(originX + sideOffset, originY, rightAngle, bulletManager, isPlayer);
    }

    private void spawnFlankBullet(float spawnX, float spawnY, float angleDeg, BulletManager bulletManager, boolean isPlayer) {
        float rad = (float) Math.toRadians(angleDeg);
        float vx = (float) Math.cos(rad) * speed;
        float vy = (float) Math.sin(rad) * speed;

        Bullet bullet = isPlayer
            ? bulletManager.spawnPlayerBullet(spawnX, spawnY, vx, vy, damage, (BulletType) null, spriteKey)
            : bulletManager.spawnEnemyBullet(spawnX, spawnY, vx, vy, damage, (BulletType) null, spriteKey);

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
    public float getSideOffset() { return sideOffset; }
    public void setSideOffset(float sideOffset) { this.sideOffset = sideOffset; }
    public float getOutwardAngleDegrees() { return outwardAngleDegrees; }
    public void setOutwardAngleDegrees(float outwardAngleDegrees) { this.outwardAngleDegrees = outwardAngleDegrees; }
    public String getSpriteKey() { return spriteKey; }
    public void setSpriteKey(String spriteKey) { this.spriteKey = spriteKey; }
}
