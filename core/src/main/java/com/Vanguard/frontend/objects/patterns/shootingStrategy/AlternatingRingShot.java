package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;

public class AlternatingRingShot implements ShootingPattern {
    private float baseSpeed;
    private float speedStep;
    private int bulletsPerRing;
    private int ringCount;
    private int damage;
    private String[] spriteKeys;
    private float phaseStepDegrees;
    private float currentPhase = 0f;
    private BulletMovementPattern bulletMovementPattern;

    public AlternatingRingShot(float baseSpeed, float speedStep, int bulletsPerRing, int ringCount,
                               int damage, float phaseStepDegrees, String... spriteKeys) {
        this.baseSpeed = baseSpeed;
        this.speedStep = speedStep;
        this.bulletsPerRing = Math.max(1, bulletsPerRing);
        this.ringCount = Math.max(1, ringCount);
        this.damage = damage;
        this.phaseStepDegrees = phaseStepDegrees;
        this.spriteKeys = (spriteKeys != null && spriteKeys.length > 0) ? spriteKeys : new String[]{null};
    }

    public AlternatingRingShot(float baseSpeed, float speedStep, int bulletsPerRing, int ringCount, int damage) {
        this(baseSpeed, speedStep, bulletsPerRing, ringCount, damage, 15f, (String[]) null);
    }

    public AlternatingRingShot withBulletMovement(BulletMovementPattern pattern) {
        this.bulletMovementPattern = pattern;
        return this;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (bulletManager == null) return;

        float angleStep = 360f / bulletsPerRing;

        for (int ring = 0; ring < ringCount; ring++) {
            float ringSpeed = Math.max(10f, baseSpeed + ring * speedStep);
            float ringAngleOffset = currentPhase + ring * (angleStep / 2f);
            String spriteKey = spriteKeys[ring % spriteKeys.length];

            for (int i = 0; i < bulletsPerRing; i++) {
                float angleDeg = ringAngleOffset + i * angleStep;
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

        currentPhase = (currentPhase + phaseStepDegrees) % 360f;
    }

    public float getBaseSpeed() { return baseSpeed; }
    public void setBaseSpeed(float baseSpeed) { this.baseSpeed = baseSpeed; }
    public float getSpeedStep() { return speedStep; }
    public void setSpeedStep(float speedStep) { this.speedStep = speedStep; }
    public int getBulletsPerRing() { return bulletsPerRing; }
    public int getRingCount() { return ringCount; }
    public int getDamage() { return damage; }
}
