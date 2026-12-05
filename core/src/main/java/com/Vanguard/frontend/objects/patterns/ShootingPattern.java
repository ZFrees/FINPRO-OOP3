package com.Vanguard.frontend.objects.patterns;

import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.systems.BulletManager;

public interface ShootingPattern {
    void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer);

    default ShootingPattern withBulletMovement(BulletMovementPattern pattern) {
        return this;   // support for bulletmovement
    }

    default void setShooterRotation(float rotationDegrees) {}
}

