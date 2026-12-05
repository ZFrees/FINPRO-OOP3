package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.entityStrategy.HoverPatrolMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.CompositeShootingPattern;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Medium ship: hovers across the upper screen and fires a 3-bullet aimed fan. */
public class Gunship extends Enemy {
    public static final int HP = 600;
    private static final float WIDTH = 74f, HEIGHT = 88f;
    private static final float BULLET_SPEED = 260f;
    private static final int BULLET_DAMAGE = 10;
    private static final int CONTACT_DAMAGE = 40;
    private static final String BULLET_SPRITE = "enemy_bullet_1";

    public Gunship(float x, float y, String name, int hp,
                   SpriteBatch batch, Texture texture, GameObject target) {
        super(x, y, WIDTH, HEIGHT, batch, texture, name, hp, 400L);
        setPower(CONTACT_DAMAGE);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        setEntityMovementPattern(new HoverPatrolMovement(40f, w - 40f - WIDTH, 90f, 0.8f, 1.6f)
            .withFirstTarget(x, Math.min(y, h - 130f))
            .withYRange(h - 230f, h - 110f)
            .withLookTarget(target, 270f));
        setShootingPattern(CompositeShootingPattern.parallel()
            .add(new AimedSpreadShot(BULLET_SPEED, 3, 40f, BULLET_DAMAGE, target, BULLET_SPRITE))
            .add(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target, BULLET_SPRITE).withSpread(30f))
            .add(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target, BULLET_SPRITE).withSpread(30f))
            .add(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target, BULLET_SPRITE).withSpread(30f))
            .add(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target, BULLET_SPRITE).withSpread(30f)));
        setShootTiming(0.8f, 1.5f, Integer.MAX_VALUE);
    }
}
