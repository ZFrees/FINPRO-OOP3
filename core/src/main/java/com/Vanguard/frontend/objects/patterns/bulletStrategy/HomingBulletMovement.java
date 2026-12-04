package com.Vanguard.frontend.objects.patterns.bulletStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.badlogic.gdx.math.MathUtils;

public class HomingBulletMovement implements BulletMovementPattern {
    private GameObject target;
    private final float turnRate;
    private float homingDuration = 1.5f;
    private float homingDelay = 0f;

    public HomingBulletMovement(GameObject target, float turnRate) {
        this.target = target;
        this.turnRate = turnRate;
    }

    public HomingBulletMovement withDuration(float seconds) {
        this.homingDuration = seconds;
        return this;
    }

    public HomingBulletMovement withDelay(float seconds) {
        this.homingDelay = seconds;
        return this;
    }

    public void setTarget(GameObject target) { this.target = target; }

    @Override
    public void move(Bullet bullet, float delta) {
        if (bullet == null) return;

        float t = bullet.getStateTime();
        boolean steering = target != null && target.isActive()
            && t >= homingDelay && t < homingDelay + homingDuration;

        if (steering) {
            float tx = target.getX() + target.getWidth() / 2f;
            float ty = target.getY() + target.getHeight() / 2f;
            float bx = bullet.getX() + bullet.getWidth() / 2f;
            float by = bullet.getY() + bullet.getHeight() / 2f;

            float desired = (float) Math.toDegrees(Math.atan2(ty - by, tx - bx));
            float diff = MathUtils.clamp(
                ((desired - bullet.getAngle() + 540f) % 360f) - 180f,   // shortest signed difference
                -turnRate * delta, turnRate * delta);
            bullet.setAngle(bullet.getAngle() + diff);
        }

        float rad = (float) Math.toRadians(bullet.getAngle());
        bullet.setX(bullet.getX() + (float) Math.cos(rad) * bullet.getSpeed() * delta);
        bullet.setY(bullet.getY() + (float) Math.sin(rad) * bullet.getSpeed() * delta);
    }
}
