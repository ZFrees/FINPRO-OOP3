package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.entityStrategy.SineWaveEntityMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;

/** Pesawat kecil dan cepat: meluncur turun sambil berkelok (gelombang sinus), menembak 1 peluru ke arah player. */
public class Interceptor extends Enemy {
    public static final int HP = 40;
    public static final String SPRITE_KEY = "air_force_4";
    public static final float DISPLAY_WIDTH = 34f;

    public Interceptor(float x, float y, float width, float height, String name, int hp, GameObject target) {
        super(x, y, width, height, null, null, name, hp, 150L);
        setEntityMovementPattern(new SineWaveEntityMovement(150f, (float) (-Math.PI / 2.0), 70f, 2.5f));
        setShootingPattern(new AimedShot(320f, 10, target, "enemy_bullet_2"));
        setShootTiming(0.6f, 1.4f, Integer.MAX_VALUE);
        setPower(30);
    }
}
