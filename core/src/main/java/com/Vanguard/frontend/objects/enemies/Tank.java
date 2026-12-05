package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.entityStrategy.LinearEntityMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;

/**
 * Tank darat (aset Artillery): bergerak turun dengan kecepatan yang sama dengan gulir peta, sehingga
 * tampak diam di tanah, dan menembak 1 peluru lurus ke arah player.
 */
public class Tank extends Enemy {
    public static final int HP = 80;
    public static final String SPRITE_KEY = "artillery_art3";
    public static final float DISPLAY_WIDTH = 36f;
    /** Harus sama dengan StageFacade.BACKGROUND_SCROLL_SPEED. */
    private static final float GROUND_SPEED = 40f;

    public Tank(float x, float y, float width, float height, String name, int hp, GameObject target) {
        super(x, y, width, height, null, null, name, hp, 250L);
        setEntityMovementPattern(new LinearEntityMovement(0f, -GROUND_SPEED));
        setShootingPattern(new AimedShot(240f, 10, target, "enemy_bullet_4"));
        setShootTiming(0.5f, 1.2f, Integer.MAX_VALUE);
        setPower(40);
    }
}
