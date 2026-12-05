package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;

public class LaserBeamShot implements ShootingPattern {
    private float speed;
    private int segmentCount;
    private float segmentSpacing;
    private int damagePerSegment;
    private GameObject target;
    private String spriteKey;
    private BulletMovementPattern bulletMovementPattern;

    public LaserBeamShot(float speed, int segmentCount, float segmentSpacing,
                         int damagePerSegment, GameObject target, String spriteKey) {
        this.speed = speed;
        this.segmentCount = Math.max(1, segmentCount);
        this.segmentSpacing = segmentSpacing;
        this.damagePerSegment = damagePerSegment;
        this.target = target;
        this.spriteKey = spriteKey;
    }

    public LaserBeamShot(float speed, int segmentCount, float segmentSpacing, int damagePerSegment) {
        this(speed, segmentCount, segmentSpacing, damagePerSegment, null, "bullet_laser");
    }

    public LaserBeamShot(float speed, int damagePerSegment) {
        this(speed, 6, 10f, damagePerSegment, null, "bullet_laser");
    }

    public LaserBeamShot withBulletMovement(BulletMovementPattern pattern) {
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
        float dirX = (float) Math.cos(rad);
        float dirY = (float) Math.sin(rad);
        float vx = dirX * speed;
        float vy = dirY * speed;

        for (int i = 0; i < segmentCount; i++) {
            float spawnX = originX + dirX * (i * segmentSpacing);
            float spawnY = originY + dirY * (i * segmentSpacing);

            Bullet bullet = isPlayer
                ? bulletManager.spawnPlayerBullet(spawnX, spawnY, vx, vy, damagePerSegment, BulletType.LASER, spriteKey)
                : bulletManager.spawnEnemyBullet(spawnX, spawnY, vx, vy, damagePerSegment, BulletType.LASER, spriteKey);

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
    public int getSegmentCount() { return segmentCount; }
    public void setSegmentCount(int segmentCount) { this.segmentCount = Math.max(1, segmentCount); }
    public float getSegmentSpacing() { return segmentSpacing; }
    public void setSegmentSpacing(float segmentSpacing) { this.segmentSpacing = segmentSpacing; }
    public int getDamagePerSegment() { return damagePerSegment; }
    public void setDamagePerSegment(int damagePerSegment) { this.damagePerSegment = damagePerSegment; }
    public GameObject getTarget() { return target; }
    public void setTarget(GameObject target) { this.target = target; }
}
