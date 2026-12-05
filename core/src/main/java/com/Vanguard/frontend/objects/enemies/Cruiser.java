package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.entityStrategy.LinearEntityMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;

/** Pesawat berat: lambat, lebar, HP besar, menembak 5 peluru menyebar ke arah player. */
public class Cruiser extends Enemy {
    public static final int HP = 300;
    public static final String SPRITE_KEY = "air_force_5";
    public static final float DISPLAY_WIDTH = 100f;

    public Cruiser(float x, float y, float width, float height, String name, int hp, GameObject target) {
        super(x, y, width, height, null, null, name, hp, 900L);
        setEntityMovementPattern(new LinearEntityMovement(0f, -28f));
        setShootingPattern(new AimedSpreadShot(220f, 5, 70f, 10, target, "enemy_bullet_5"));
        setShootTiming(1.0f, 1.8f, Integer.MAX_VALUE);
        setPower(60);
    }
}
