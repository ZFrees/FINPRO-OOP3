package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.entityStrategy.DiveAndBankMovement;
import com.Vanguard.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.Vanguard.frontend.objects.patterns.entityStrategy.HoverPatrolMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Betty extends Enemy {
    private static final float BULLET_SPEED = 500f;
    private static final int BULLET_DAMAGE = 10;
    private int power = 50; //collision dmg btw not bullet


    private void setCustomAttributes() {
        this.shootDelay = 1f;
        this.shootInterval = 1.5f;
        this.maxShots = 100;
    }

    //custom pattern
    public Betty(String name, int hp, SpriteBatch batch, Texture texture, GameObject target, ShootingPattern shootingPattern, EntityMovementPattern movementPattern) {
        super(150, 380, 60, 60, batch, texture, name, hp, 2500L);
        setCustomAttributes();
        rotationInit();
        setPower(power);
    }

    //preset pattern
    public Betty(String name, int hp, SpriteBatch batch, Texture texture, GameObject target) {
        super(150, 380, 60, 60, batch, texture, name, hp, 2500L);
        setCustomAttributes();
        rotationInit();
        this.setEntityMovementPattern(new DiveAndBankMovement(120f, 270f, 1.0f, 90f, 1.0f));
        this.setShootingPattern(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target));
        setPower(power);
    }

    //custom pattern AND position
    public Betty(float x, float y, String name, int hp, SpriteBatch batch, Texture texture, GameObject target, ShootingPattern shootingPattern, EntityMovementPattern movementPattern) {
        super(x, y, 60, 60, batch, texture, name, hp, 2500L);
        setCustomAttributes();
        rotationInit();
        setPower(power);
    }

    //preset pattern AND position
    public Betty(float x, float y, String name, int hp, SpriteBatch batch, Texture texture, GameObject target) {
        super(x, y, 72, 72, batch, texture, name, hp, 2500L);
        setCustomAttributes();
        rotationInit();
        float num = (int)(Math.random() * 180) - 90; //randomize angle;
        this.setEntityMovementPattern(new HoverPatrolMovement(40f, w - 76f, 160f, 1f, 2.5f)
            .withFirstTarget(w / 2f, h - 150f)
            .withLookTarget(target, 270f));
        this.setShootingPattern(new AimedSpreadShot(BULLET_SPEED, 5, 40f, BULLET_DAMAGE, target));
        setPower(power);
    }

    public void rotationInit() {
        setRotateToHeading(false, 90f);
    }

    public void setPower(int power) {
        this.power = power;
    }

}
