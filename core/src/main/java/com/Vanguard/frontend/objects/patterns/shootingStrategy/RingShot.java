package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;

public class RingShot implements ShootingPattern {
    private float speed;
    private int bulletCount;
    private int damage;
    private GameObject aimedAt;
    private String spriteKey;
    private float startAngleOffset = 0f;
    private int rings = 1;
    private float minSpeed;
    private BulletMovementPattern bulletMovementPattern;

    public RingShot(float speed, int bulletCount, int damage, GameObject aimedAt, String spriteKey) {
        this.speed = speed;
        this.bulletCount = Math.max(1, bulletCount);
        this.damage = damage;
        this.aimedAt = aimedAt;
        this.spriteKey = spriteKey;
        this.minSpeed = speed;
    }

    public RingShot(float speed, int bulletCount, int damage, GameObject aimedAt) {
        this(speed, bulletCount, damage, aimedAt, null);
    }

    public RingShot(float speed, int bulletCount, int damage) {
        this(speed, bulletCount, damage, null, null);
    }

    public RingShot withRings(int rings, float minSpeed) {
        this.rings = Math.max(1, rings);
        this.minSpeed = minSpeed;
        return this;
    }

    public RingShot withAngleOffset(float offsetDegrees) {
        this.startAngleOffset = offsetDegrees;
        return this;
    }

    public RingShot withBulletMovement(BulletMovementPattern pattern) {
        this.bulletMovementPattern = pattern;
        return this;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (bulletManager == null) return;

        float baseAngle = startAngleOffset;
        if (aimedAt != null && !aimedAt.isDestroyed()) {
            float tx = aimedAt.getX() + aimedAt.getWidth() / 2f;
            float ty = aimedAt.getY() + aimedAt.getHeight() / 2f;
            baseAngle += (float) Math.toDegrees(Math.atan2(ty - originY, tx - originX));
        } else {
            baseAngle += isPlayer ? 90f : 270f;
        }

        float angleStep = 360f / bulletCount;

        for (int ring = 0; ring < rings; ring++) {
            float ringSpeed = (rings > 1)
                ? speed - (speed - minSpeed) * ring / (rings - 1)
                : speed;

            for (int i = 0; i < bulletCount; i++) {
                float angleDeg = baseAngle + i * angleStep;
                float rad = (float) Math.toRadians(angleDeg);
                float vx = (float) Math.cos(rad) * ringSpeed;
                float vy = (float) Math.sin(rad) * ringSpeed;

                Bullet bullet = isPlayer
                    ? bulletManager.spawnPlayerBullet(originX, originY, vx, vy, damage, (BulletType) null, spriteKey)
                    : bulletManager.spawnEnemyBullet(originX, originY, vx, vy, damage, (BulletType) null, spriteKey);

                if (bullet != null) {
                    bullet.setAngle(angleDeg);
                    bullet.setSpeed(ringSpeed);
                    if (bulletMovementPattern != null) {
                        bullet.setMovementPattern(bulletMovementPattern);
                    }
                }
            }
        }
    }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; }
    public int getBulletCount() { return bulletCount; }
    public void setBulletCount(int bulletCount) { this.bulletCount = Math.max(1, bulletCount); }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public GameObject getAimedAt() { return aimedAt; }
    public void setAimedAt(GameObject aimedAt) { this.aimedAt = aimedAt; }
    public String getSpriteKey() { return spriteKey; }
    public void setSpriteKey(String spriteKey) { this.spriteKey = spriteKey; }
}
