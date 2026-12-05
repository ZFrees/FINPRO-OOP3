package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.FantasySealMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.HomingBulletMovement;
import com.Vanguard.frontend.systems.AssetManager;
import com.Vanguard.frontend.systems.BulletManager;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.List;

public class VMissileShot implements ShootingPattern {
    private final boolean homingMode; // true = HomingBulletMovement (h), false = FantasySealMovement (m)
    private final int missileLevel;   // 1..4 -> missile1..missile4
    private final int damage;
    private final float speed;
    private final List<GameObject> entities;

    public VMissileShot(boolean homingMode, int missileLevel, int damage, float speed, List<GameObject> entities) {
        this.homingMode = homingMode;
        this.missileLevel = Math.max(1, Math.min(4, missileLevel));
        this.damage = damage;
        this.speed = speed;
        this.entities = entities;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (bulletManager == null) return;

        // 4 jalur V: 2 di kiri (outer -24, inner -12) dan 2 di kanan (inner +12, outer +24)
        float[] xOffsets = { -24f, -12f, 12f, 24f };
        float[] yOffsets = { -10f,  -4f, -4f, -10f };
        float[] angles   = { 112f, 100f, 80f,  68f };

        String animKey = "missile" + missileLevel;
        Animation<TextureRegion> anim = AssetManager.getInstance().getAnimation(animKey);

        for (int i = 0; i < 4; i++) {
            float angleDeg = angles[i];
            float rad = (float) Math.toRadians(angleDeg);
            float vx = (float) Math.cos(rad) * speed;
            float vy = (float) Math.sin(rad) * speed;

            Bullet missile = bulletManager.spawnPlayerBullet(
                originX + xOffsets[i],
                originY + yOffsets[i],
                vx, vy,
                damage,
                BulletType.MISSILES,
                animKey
            );

            if (missile != null) {
                missile.setAngle(angleDeg);
                missile.setSpeed(speed);
                if (anim != null) {
                    missile.setAnimation(anim);
                }
                if (homingMode) {
                    missile.setMovementPattern(new HomingBulletMovement(entities, speed, 260f, 3.0f));
                } else {
                    missile.setMovementPattern(new FantasySealMovement(entities, 0.22f, speed * 1.15f, 320f));
                }
            }
        }
    }
}
