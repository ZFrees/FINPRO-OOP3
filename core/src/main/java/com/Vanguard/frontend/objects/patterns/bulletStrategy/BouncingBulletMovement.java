package com.Vanguard.frontend.objects.patterns.bulletStrategy;

import com.Vanguard.frontend.objects.bullets.Bullet;

public class BouncingBulletMovement implements BulletMovementPattern {
    private final float minX, maxX, minY, maxY;
    private final int maxBounces;

    private boolean bounceLeft = true;
    private boolean bounceRight = true;
    private boolean bounceTop = true;
    private boolean bounceBottom = false;   // open bottom so enemy bullets can leave
    private float speedRetention = 1f;      // 1 = no loss, 0.8 = loses 20% per bounce

    public BouncingBulletMovement(float minX, float maxX, float minY, float maxY, int maxBounces) {
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
        this.maxBounces = maxBounces;
    }

    public BouncingBulletMovement withWalls(boolean left, boolean right, boolean top, boolean bottom) {
        this.bounceLeft = left;
        this.bounceRight = right;
        this.bounceTop = top;
        this.bounceBottom = bottom;
        return this;
    }

    public BouncingBulletMovement withSpeedRetention(float retention) {
        this.speedRetention = retention;
        return this;
    }

    @Override
    public void move(Bullet bullet, float delta) {
        if (bullet == null) return;

        float rad = (float) Math.toRadians(bullet.getAngle());
        float x = bullet.getX() + (float) Math.cos(rad) * bullet.getSpeed() * delta;
        float y = bullet.getY() + (float) Math.sin(rad) * bullet.getSpeed() * delta;

        if (bullet.getBounces() < maxBounces) {
            float angle = bullet.getAngle();
            float w = bullet.getWidth(), h = bullet.getHeight();
            boolean bounced = false;

            if (bounceLeft && x < minX) {
                x = minX;
                angle = 180f - angle;       // mirror across a vertical wall
                bounced = true;
            } else if (bounceRight && x + w > maxX) {
                x = maxX - w;
                angle = 180f - angle;
                bounced = true;
            }

            if (bounceTop && y + h > maxY) {
                y = maxY - h;
                angle = -angle;             // mirror across a horizontal wall
                bounced = true;
            } else if (bounceBottom && y < minY) {
                y = minY;
                angle = -angle;
                bounced = true;
            }

            if (bounced) {
                bullet.setAngle(angle);
                bullet.setSpeed(bullet.getSpeed() * speedRetention);
                bullet.addBounce();         // a corner hit counts as one bounce
            }
        }

        bullet.setX(x);
        bullet.setY(y);
    }
}
