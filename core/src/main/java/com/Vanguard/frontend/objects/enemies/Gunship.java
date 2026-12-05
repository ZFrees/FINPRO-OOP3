package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.entityStrategy.HoverPatrolMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;
import com.badlogic.gdx.Gdx;

/** Pesawat sedang: melayang bolak-balik di bagian atas layar dan menembak 3 peluru menyebar ke arah player. */
public class Gunship extends Enemy {
    public static final int HP = 120;
    public static final String SPRITE_KEY = "air_force_9";
    public static final float DISPLAY_WIDTH = 52f;

    public Gunship(float x, float y, float width, float height, String name, int hp, GameObject target) {
        super(x, y, width, height, null, null, name, hp, 400L);
        float w = (Gdx.graphics != null) ? Gdx.graphics.getWidth() : 640f;
        float h = (Gdx.graphics != null) ? Gdx.graphics.getHeight() : 480f;
        setEntityMovementPattern(new HoverPatrolMovement(40f, w - 40f - width, 90f, 0.8f, 1.6f)
            .withFirstTarget(x, Math.min(y, h - 130f))
            .withYRange(h - 230f, h - 110f));
        setShootingPattern(new AimedSpreadShot(260f, 3, 40f, 10, target, "enemy_bullet_3"));
        setShootTiming(0.8f, 1.5f, Integer.MAX_VALUE);
        setPower(40);
    }
}
