package com.Vanguard.frontend.objects.specials;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Second special: 30 missiles launched straight up from the bottom of the map. */
public class MissileWeapon implements SpecialWeapon {
    private static final float COOLDOWN = 5f;
    private static final int MISSILE_DAMAGE = 10;

    private final SpriteBatch batch;
    private final Texture missileTexture;

    public MissileWeapon(SpriteBatch batch, Texture missileTexture) {
        this.batch = batch;
        this.missileTexture = missileTexture;
    }

    @Override public String getName() { return "Missiles"; }
    @Override public float getCooldown() { return COOLDOWN; }

    @Override
    public SpecialAttack fire(float originX, float originY, int power) {
        // The barrage starts at the bottom of the map, so the player's position is not needed.
        return new MissileAttack(MISSILE_DAMAGE, batch, missileTexture);
    }
}
