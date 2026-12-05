package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;

public class VFormationShot implements ShootingPattern {
    private float speed;
    private int damage;
    private float lateralSpacing;
    private float longitudinalStep;
    private GameObject target;
    private String spriteKey;
    private BulletMovementPattern bulletMovementPattern;

    public VFormationShot(float speed, int damage, float lateralSpacing, float longitudinalStep,
                          GameObject target, String spriteKey) {
        this.speed = speed;
        this.damage = damage;
        this.lateralSpacing = lateralSpacing;
        this.longitudinalStep = longitudinalStep;
        this.target = target;
        this.spriteKey = spriteKey;
    }

    public VFormationShot(float speed, int damage, float lateralSpacing, float longitudinalStep) {
        this(speed, damage, lateralSpacing, longitudinalStep, null, null);
    }

    public VFormationShot(float speed, int damage) {
        this(speed, damage, 14f, 14f, null, null);
    }

    public VFormationShot withTarget(GameObject target) {
        this.target = target;
        return this;
    }

    public VFormationShot withBulletMovement(BulletMovementPattern pattern) {
        this.bulletMovementPattern = pattern;
        return this;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (bulletManager == null) return;

        float angleDeg;
        if (target != null && !target.isDestroyed()) {
            float tx = target.getX() + target.getWidth() / 2f;
            float ty = target.getY() + target.getHeight() / 2f;
            angleDeg = (float) Math.toDegrees(Math.atan2(ty - originY, tx - originX));
        } else {
            angleDeg = isPlayer ? 90f : 270f;
        }

        float rad = (float) Math.toRadians(angleDeg);
        float fwdX = (float) Math.cos(rad);
        float fwdY = (float) Math.sin(rad);
        float rightX = fwdY;
        float rightY = -fwdX;

        float vx = fwdX * speed;
        float vy = fwdY * speed;

        // 5 peluru membentuk huruf "V" mengarah ke depan:
        // indeks 0: ujung depan (tip)
        // indeks 1 & 2: sayap tengah (-1, +1)
        // indeks 3 & 4: sayap luar (-2, +2)
        int[] lateralOffsets = { 0, -1, 1, -2, 2 };
        int[] backSteps = { 0, 1, 1, 2, 2 };

        for (int i = 0; i < lateralOffsets.length; i++) {
            float lat = lateralOffsets[i] * lateralSpacing;
            float back = backSteps[i] * longitudinalStep;

            float spawnX = originX + rightX * lat - fwdX * back;
            float spawnY = originY + rightY * lat - fwdY * back;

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
    }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public float getLateralSpacing() { return lateralSpacing; }
    public void setLateralSpacing(float lateralSpacing) { this.lateralSpacing = lateralSpacing; }
    public float getLongitudinalStep() { return longitudinalStep; }
    public void setLongitudinalStep(float longitudinalStep) { this.longitudinalStep = longitudinalStep; }
}
