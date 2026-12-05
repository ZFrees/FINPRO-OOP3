package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.entityStrategy.SineWaveEntityMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Small fast ship: dives in a sine weave and fires single aimed shots. */
public class Interceptor extends Enemy {
    public static final int HP = 150;
    private static final float WIDTH = 34f, HEIGHT = 34f;
    private static final float DIVE_SPEED = 150f;
    private static final float WEAVE_AMPLITUDE = 70f;
    private static final float WEAVE_FREQUENCY = 2.5f;   // radians per second
    private static final float BULLET_SPEED = 320f;
    private static final int BULLET_DAMAGE = 10;
    private static final int CONTACT_DAMAGE = 30;
    private static final String BULLET_SPRITE = "enemy_bullet_2";

    public Interceptor(float x, float y, String name, int hp,
                       SpriteBatch batch, Texture texture, GameObject target) {
        super(x, y, WIDTH, HEIGHT, batch, texture, name, hp, 150L);
        setPower(CONTACT_DAMAGE);

        // SineWaveEntityMovement uses radians: -PI/2 is straight down
        setEntityMovementPattern(new SineWaveEntityMovement(
            DIVE_SPEED, (float) (-Math.PI / 2.0), WEAVE_AMPLITUDE, WEAVE_FREQUENCY));
        setRotateToHeading(true, 270f);   // banks along the weave
        setShootingPattern(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target, BULLET_SPRITE));
        setShootTiming(0.6f, 1.4f, Integer.MAX_VALUE);
    }
}
