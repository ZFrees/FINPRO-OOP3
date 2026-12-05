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
    private static final float BULLET_SPEED = 400f;
    private static final int BULLET_DAMAGE = 10;
    private static final int CONTACT_DAMAGE = 50; //collision dmg btw not bullet
    private static final String BULLET_SPRITE = "enemy_bullet_3";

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
        setPower(CONTACT_DAMAGE);
    }

    //preset pattern
    public Betty(String name, int hp, SpriteBatch batch, Texture texture, GameObject target) {
        super(150, 380, 60, 60, batch, texture, name, hp, 2500L);
        setCustomAttributes();
        rotationInit();
        this.setEntityMovementPattern(new DiveAndBankMovement(120f, 270f, 1.0f, 90f, 1.0f));
        this.setShootingPattern(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target, BULLET_SPRITE));
        setPower(CONTACT_DAMAGE);
    }

    //custom pattern AND position
    public Betty(float x, float y, String name, int hp, SpriteBatch batch, Texture texture, GameObject target, ShootingPattern shootingPattern, EntityMovementPattern movementPattern) {
        super(x, y, 60, 60, batch, texture, name, hp, 2500L);
        setCustomAttributes();
        rotationInit();
        setPower(CONTACT_DAMAGE);
    }

    //preset pattern AND position
    public Betty(float x, float y, String name, int hp, SpriteBatch batch, Texture texture, GameObject target) {
        super(x, y, 72, 72, batch, texture, name, hp, 2500L);
        setCustomAttributes();
        rotationInit();
        this.setEntityMovementPattern(new HoverPatrolMovement(40f, w - 76f, 160f, 0.5f, 1.25f)
            .withFirstTarget(w / 2f, h - 150f)
            .withLookTarget(target, 270f)
            .withYRange(200, 400));
        this.setShootingPattern(new AimedSpreadShot(BULLET_SPEED, 6, 60f, BULLET_DAMAGE, target, BULLET_SPRITE));
        setPower(CONTACT_DAMAGE);
    }

    public void rotationInit() {
        setRotateToHeading(false, 90f);
    }


}
