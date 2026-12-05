package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BouncingBulletMovement;
import com.Vanguard.frontend.objects.patterns.entityStrategy.DiveAndBankMovement;
import com.Vanguard.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Bouncer extends Enemy {
    private static final float BULLET_SPEED = 500f;
    private static final int BULLET_DAMAGE = 10;
    private static final int CONTACT_DAMAGE = 50;
    private static final String BULLET_SPRITE = "enemy_bullet_1";

    //custom pattern
    public Bouncer(String name, int hp, SpriteBatch batch, Texture texture, GameObject target, ShootingPattern shootingPattern, EntityMovementPattern movementPattern) {
        super(150, 380, 36, 36, batch, texture, name, hp, 750L);
        rotationInit();
        setPower(CONTACT_DAMAGE);
    }

    //preset pattern
    //preset pattern
    public Bouncer(float x, float y, String name, int hp, SpriteBatch batch, Texture texture) {
        super(x, y, 36, 36, batch, texture, name, hp, 750L);
        rotationInit();
        setPower(CONTACT_DAMAGE);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        float bank = (int) (Math.random() * 180) - 90;

        boolean onRight = (x + 36f / 2f) > w / 2f;
        float startAngle = onRight ? 225f : 315f;

        setEntityMovementPattern(new DiveAndBankMovement(400f, startAngle, 0.5f, bank, 1.0f));
        setShootingPattern(new SpreadShot(BULLET_SPEED, 2, 180f, BULLET_DAMAGE,
            new BouncingBulletMovement(0f, w, 0f, h, 3)
                .withWalls(true, true, true, true), BULLET_SPRITE)
            .withFollowRotation(true));
    }

    public void rotationInit() {
        setRotateToHeading(true, 270f);
    }


}
