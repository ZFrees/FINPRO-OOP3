package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;

public class AimedSpreadShot implements ShootingPattern {
    private float speed;
    private int numBullets;
    private float spreadAngleDegrees;
    private int damage;
    private GameObject target;
    private String spriteKey;
    private float angleOffset = 0f;
    private BulletMovementPattern bulletMovementPattern;

    public AimedSpreadShot(float speed, int numBullets, float spreadAngleDegrees,
                           int damage, GameObject target, String spriteKey) {
        this.speed = speed;
        this.numBullets = Math.max(1, numBullets);
        this.spreadAngleDegrees = spreadAngleDegrees;
        this.damage = damage;
        this.target = target;
        this.spriteKey = spriteKey;
    }

    public AimedSpreadShot(float speed, int numBullets, float spreadAngleDegrees,
                           int damage, GameObject target) {
        this(speed, numBullets, spreadAngleDegrees, damage, target, null);
    }

    public AimedSpreadShot withAngleOffset(float degrees) {
        this.angleOffset = degrees;
        return this;
    }

    public AimedSpreadShot withBulletMovement(BulletMovementPattern pattern) {
        this.bulletMovementPattern = pattern;
        return this;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (bulletManager == null) return;

        float centerAngle;
        if (target != null) {
            float tx = target.getX() + target.getWidth() / 2f;
            float ty = target.getY() + target.getHeight() / 2f;
            centerAngle = (float) Math.toDegrees(Math.atan2(ty - originY, tx - originX));
        } else {
            centerAngle = isPlayer ? 90f : 270f;   // no target: straight ahead
        }
        centerAngle += angleOffset;

        // a single bullet goes down the center line instead of being pushed to the fan's edge
        float startAngle = (numBullets > 1) ? centerAngle - spreadAngleDegrees / 2f : centerAngle;
        float angleStep = (numBullets > 1) ? spreadAngleDegrees / (numBullets - 1) : 0f;

        for (int i = 0; i < numBullets; i++) {
            float angleDeg = startAngle + i * angleStep;
            float rad = (float) Math.toRadians(angleDeg);
            float vx = (float) (speed * Math.cos(rad));
            float vy = (float) (speed * Math.sin(rad));

            Bullet bullet;
            if (isPlayer) {
                bullet = bulletManager.spawnPlayerBullet(originX, originY, vx, vy, damage, null, spriteKey);
            } else {
                bullet = bulletManager.spawnEnemyBullet(originX, originY, vx, vy, damage, null, spriteKey);
            }

            if (bullet != null) {
                bullet.setAngle(angleDeg);
                bullet.setSpeed(speed);
                if (bulletMovementPattern != null) bullet.setMovementPattern(bulletMovementPattern);
            }
        }
    }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; }
    public int getNumBullets() { return numBullets; }
    public void setNumBullets(int numBullets) { this.numBullets = Math.max(1, numBullets); }
    public float getSpreadAngleDegrees() { return spreadAngleDegrees; }
    public void setSpreadAngleDegrees(float degrees) { this.spreadAngleDegrees = degrees; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public GameObject getTarget() { return target; }
    public void setTarget(GameObject target) { this.target = target; }
    public String getSpriteKey() { return spriteKey; }
    public void setSpriteKey(String spriteKey) { this.spriteKey = spriteKey; }
}
