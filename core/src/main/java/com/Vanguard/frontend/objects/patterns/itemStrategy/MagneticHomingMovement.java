package com.Vanguard.frontend.objects.patterns.itemStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;

public class MagneticHomingMovement implements ItemMovementPattern {
    private final Player target;
    private final float triggerRadius;
    private final float initialFallSpeed;
    private final float maxSpeed;
    private final float acceleration;
    private float currentSpeed;
    private boolean magnetized = false;

    public MagneticHomingMovement(Player target, float triggerRadius, float initialFallSpeed, float maxSpeed, float acceleration) {
        this.target = target;
        this.triggerRadius = triggerRadius;
        this.initialFallSpeed = initialFallSpeed;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.currentSpeed = initialFallSpeed;
    }

    public MagneticHomingMovement(Player target, float triggerRadius, float maxSpeed) {
        this(target, triggerRadius, 50f, maxSpeed, 7f);
    }

    @Override
    public void move(GameObject item, float delta) {
        if (item == null || target == null || target.isDestroyed()) return;

        float ix = item.getX() + item.getWidth() / 2f;
        float iy = item.getY() + item.getHeight() / 2f;
        float px = target.getX() + target.getWidth() / 2f;
        float py = target.getY() + target.getHeight() / 2f;

        float dx = px - ix;
        float dy = py - iy;
        float dist = (float) Math.hypot(dx, dy);

        boolean boostMagnet = target.isBoostActive();
        if (!magnetized && (boostMagnet || dist <= triggerRadius)) {
            magnetized = true;
            currentSpeed = Math.max(currentSpeed, boostMagnet ? 280f : 140f);
        }

        if (magnetized && dist > 0.001f) {
            float effectiveMaxSpeed = boostMagnet ? Math.max(maxSpeed, 480f) : maxSpeed;
            float effectiveAccel = boostMagnet ? acceleration * 1.6f : acceleration;
            currentSpeed = Math.min(effectiveMaxSpeed, currentSpeed + effectiveAccel * 60f * delta);
            item.setX(item.getX() + (dx / dist) * currentSpeed * delta);
            item.setY(item.getY() + (dy / dist) * currentSpeed * delta);
        } else {
            item.setY(item.getY() - initialFallSpeed * delta);
        }
    }

    public boolean isMagnetized() {
        return magnetized;
    }
}
