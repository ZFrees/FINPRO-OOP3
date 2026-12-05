package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.HomingBulletMovement;
import com.Vanguard.frontend.objects.patterns.entityStrategy.HoverPatrolMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.List;

public class Homer extends Enemy {
    private static final float WIDTH = 36f, HEIGHT = 36f;
    private static final float BULLET_SPEED = 450f;
    private static final int BULLET_DAMAGE = 10;
    private static final float TURN_RATE = 80f;
    private static final float HOMING_DELAY = 0.4f;
    private static final float HOMING_TIME = 2.0f;

    public Homer(float x, float y, String name, int hp,
                 SpriteBatch batch, Texture texture, GameObject target) {
        super(x, y, WIDTH, HEIGHT, batch, texture, name, hp, 600L);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        setEntityMovementPattern(new HoverPatrolMovement(40f, w - 40f - WIDTH, 100f, 1f, 2f)
            .withFirstTarget(x, Math.min(y, h - 140f))
            .withLookTarget(target, 270f));

        setShootingPattern(new AimedSpreadShot(BULLET_SPEED, 3, 50f, BULLET_DAMAGE, target)
            .withBulletMovement(new HomingBulletMovement(List.of(target), BULLET_SPEED, TURN_RATE, HOMING_TIME)
                .withDelay(HOMING_DELAY)
                .withDuration(HOMING_TIME)
                .targetAnyObject()));

        setShootTiming(0.8f, 1f, Integer.MAX_VALUE);
        setBurst(2, 0.4f, 2.2f);
    }
}
