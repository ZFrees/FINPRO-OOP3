package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.systems.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** Second special: 30 missiles launched straight up from the bottom of the map. */
public class MissileWeapon implements SpecialWeapon {
    private static final float COOLDOWN = 5f;
    private static final int MISSILE_DAMAGE = 10;

    private final TextureRegion missileRegion;

    /** Memakai aset "special_missile" (missile.png) yang didaftarkan AssetManager. */
    public MissileWeapon() {
        this((TextureRegion) null);
    }

    public MissileWeapon(Texture missileTexture) {
        this(missileTexture != null ? new TextureRegion(missileTexture) : null);
    }

    public MissileWeapon(TextureRegion missileRegion) {
        this.missileRegion = missileRegion;
    }

    @Override public String getName() { return "Missiles"; }
    @Override public float getCooldown() { return COOLDOWN; }

    @Override
    public SpecialAttack fire(float originX, float originY, int power) {
        // The barrage starts at the bottom of the map, so the player's position is not needed.
        TextureRegion region = missileRegion != null
            ? missileRegion
            : AssetManager.getInstance().getTextureRegion("special_missile");
        return new MissileAttack(MISSILE_DAMAGE, region);
    }
}
