package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.entityStrategy.LinearEntityMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Heavy ship: slow, wide, high HP, fires a 5-bullet aimed fan. */
public class Cruiser extends Enemy {
    public static final int HP = 1000;
    private static final float WIDTH = 100f, HEIGHT = 100f;   // adjust to the sprite's aspect ratio
    private static final float MOVE_SPEED = -28f;
    private static final float BULLET_SPEED = 220f;
    private static final int BULLET_DAMAGE = 10;
    private static final int CONTACT_DAMAGE = 60;
    private static final String BULLET_SPRITE = "enemy_bullet_5";

    public Cruiser(float x, float y, String name, int hp,
                   SpriteBatch batch, Texture texture, GameObject target) {
        super(x, y, WIDTH, HEIGHT, batch, texture, name, hp, 900L);
        setPower(CONTACT_DAMAGE);

        setEntityMovementPattern(new LinearEntityMovement(0f, MOVE_SPEED));
        setShootingPattern(new SpreadShot(BULLET_SPEED, 10, 70f, BULLET_DAMAGE, target, BULLET_SPRITE));
        setShootTiming(1.0f, 1.8f, Integer.MAX_VALUE);
    }
}
