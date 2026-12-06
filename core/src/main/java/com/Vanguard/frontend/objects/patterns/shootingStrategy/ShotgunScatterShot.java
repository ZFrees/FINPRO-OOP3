package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;
import com.badlogic.gdx.math.MathUtils;

public class ShotgunScatterShot implements ShootingPattern {
    private float minSpeed;
    private float maxSpeed;
    private int pelletCount;
    private float spreadConeDegrees;
    private int damage;
    private GameObject target;
    private String spriteKey;
    private BulletMovementPattern bulletMovementPattern;

    public ShotgunScatterShot(float minSpeed, float maxSpeed, int pelletCount, float spreadConeDegrees,
                              int damage, GameObject target, String spriteKey) {
        this.minSpeed = minSpeed;
        this.maxSpeed = Math.max(minSpeed, maxSpeed);
        this.pelletCount = Math.max(1, pelletCount);
        this.spreadConeDegrees = spreadConeDegrees;
        this.damage = damage;
        this.target = target;
        this.spriteKey = spriteKey;
    }

    public ShotgunScatterShot(float minSpeed, float maxSpeed, int pelletCount, float spreadConeDegrees, int damage) {
        this(minSpeed, maxSpeed, pelletCount, spreadConeDegrees, damage, null, null);
    }

    public ShotgunScatterShot withTarget(GameObject target) {
        this.target = target;
        return this;
    }

    public ShotgunScatterShot withBulletMovement(BulletMovementPattern pattern) {
        this.bulletMovementPattern = pattern;
        return this;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (bulletManager == null) return;

        float centerAngle;
        if (target != null && !target.isDestroyed()) {
            float tx = target.getX() + target.getWidth() / 2f;
            float ty = target.getY() + target.getHeight() / 2f;
            centerAngle = (float) Math.toDegrees(Math.atan2(ty - originY, tx - originX));
        } else {
            centerAngle = isPlayer ? 90f : 270f;
        }

        float halfCone = spreadConeDegrees / 2f;

        for (int i = 0; i < pelletCount; i++) {
            float angleDeg = centerAngle + MathUtils.random(-halfCone, halfCone);
            float pelletSpeed = MathUtils.random(minSpeed, maxSpeed);
            float rad = (float) Math.toRadians(angleDeg);
            float vx = (float) Math.cos(rad) * pelletSpeed;
            float vy = (float) Math.sin(rad) * pelletSpeed;

            Bullet bullet = isPlayer
                ? bulletManager.spawnPlayerBullet(originX, originY, vx, vy, damage, (BulletType) null, spriteKey)
                : bulletManager.spawnEnemyBullet(originX, originY, vx, vy, damage, (BulletType) null, spriteKey);

            if (bullet != null) {
                bullet.setAngle(angleDeg);
                bullet.setSpeed(pelletSpeed);
                if (bulletMovementPattern != null) {
                    bullet.setMovementPattern(bulletMovementPattern);
                }
            }
        }
    }

    public float getMinSpeed() { return minSpeed; }
    public void setMinSpeed(float minSpeed) { this.minSpeed = minSpeed; }
    public float getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(float maxSpeed) { this.maxSpeed = maxSpeed; }
    public int getPelletCount() { return pelletCount; }
    public void setPelletCount(int pelletCount) { this.pelletCount = Math.max(1, pelletCount); }
    public float getSpreadConeDegrees() { return spreadConeDegrees; }
    public void setSpreadConeDegrees(float spreadConeDegrees) { this.spreadConeDegrees = spreadConeDegrees; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
}
