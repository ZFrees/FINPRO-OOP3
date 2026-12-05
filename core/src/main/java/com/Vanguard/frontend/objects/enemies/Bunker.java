package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Bunker: musuh diam yang menembakkan peluru plasma lurus ke arah player tiap 1 detik.
 * HP = 5x Fighter, damage (peluru dan tabrakan) = 3x Fighter.
 */
public class Bunker extends Enemy {
    private static final int FIGHTER_HP = 50;
    private static final int FIGHTER_BULLET_DAMAGE = 10;
    private static final int FIGHTER_CONTACT_DAMAGE = 50;

    public static final int HP = FIGHTER_HP * 5;                       // 250
    private static final int BULLET_DAMAGE = FIGHTER_BULLET_DAMAGE * 3; // 30
    private static final int CONTACT_DAMAGE = FIGHTER_CONTACT_DAMAGE * 3; // 150

    private static final float BULLET_SPEED = 500f;
    private static final float FIRE_INTERVAL = 1f;                      // detik
    public static final String BULLET_SPRITE_KEY = "enemy_plasma";

    public Bunker(float x, float y, String name, int hp, SpriteBatch batch, Texture texture, GameObject target) {
        super(x, y, 39, 37, batch, texture, name, hp, 1500L);
        // Tidak ada movementPattern -> diam di tempat.
        setPower(CONTACT_DAMAGE);
        setShootingPattern(new AimedShot(BULLET_SPEED, BULLET_DAMAGE, target, BULLET_SPRITE_KEY));

        // Tembak terus-menerus tiap 1 detik (default Enemy berhenti setelah 5 tembakan).
        this.shootDelay = FIRE_INTERVAL;
        this.shootInterval = FIRE_INTERVAL;
        this.maxShots = Integer.MAX_VALUE;
    }
}
