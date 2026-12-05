package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.entityStrategy.DiveAndBankMovement;
import com.Vanguard.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Fighter extends Enemy {
    private static final float BULLET_SPEED = 500f;
    private static final int BULLET_DAMAGE = 10;
    private static final int CONTACT_DAMAGE = 50; //collision dmg btw not bullet
    private static final String BULLET_SPRITE = "enemy_bullet_4";

    //custom pattern
    public Fighter(String name, int hp, SpriteBatch batch, Texture texture, GameObject target, ShootingPattern shootingPattern, EntityMovementPattern movementPattern) {
        super(150, 380, 36, 36, batch, texture, name, hp, 500L);
        rotationInit();
        setPower(CONTACT_DAMAGE);
    }

    //preset pattern
    public Fighter(String name, int hp, SpriteBatch batch, Texture texture, GameObject target) {
        super(150, 380, 36, 36, batch, texture, name, hp, 500L);
        rotationInit();
        this.setEntityMovementPattern(new DiveAndBankMovement(80f, 270f, 1.0f, 90f, 1.0f));
        this.setShootingPattern(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target, BULLET_SPRITE));
        setPower(CONTACT_DAMAGE);
    }

    //custom pattern AND position
    public Fighter(float x, float y, String name, int hp, SpriteBatch batch, Texture texture, GameObject target, ShootingPattern shootingPattern, EntityMovementPattern movementPattern) {
        super(x, y, 36, 36, batch, texture, name, hp, 500L);
        rotationInit();
        setPower(CONTACT_DAMAGE);
    }

    //preset pattern AND position
    public Fighter(float x, float y, String name, int hp, SpriteBatch batch, Texture texture, GameObject target) {
        super(x, y, 36, 36, batch, texture, name, hp, 500L);
        rotationInit();
        float num = (int)(Math.random() * 180) - 90; //randomize angle;
        this.setEntityMovementPattern(new DiveAndBankMovement(300f, 270f, 1f, num, 1.0f));
        this.setShootingPattern(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target, BULLET_SPRITE));
        setPower(CONTACT_DAMAGE);
    }

    public void rotationInit() {
        setRotateToHeading(true, 90f);
    }


}
