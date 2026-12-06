package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.systems.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** Second special: missiles (100/300/300 by level; level 3 homes in on enemies) launched up from the bottom of the map. */
public class MissileWeapon implements SpecialWeapon {
    private static final float COOLDOWN = 5f;
    private static final int MISSILE_DAMAGE = 10;

    public static final int MAX_LEVEL = 3;
    /** Level bawaan: semua special weapon mulai dari level 1 dan dinaikkan lewat sesi belanja. */
    public static final int DEFAULT_LEVEL = 1;
    private static final int[] LEVEL_COUNT = {100, 300, 300};
    private static final float[] LEVEL_WINDOW = {10.0f, 15.0f, 15.0f};

    private int level = DEFAULT_LEVEL;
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

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = Math.max(1, Math.min(MAX_LEVEL, level)); }

    @Override public String getName() { return "Missiles"; }
    @Override public float getCooldown() { return COOLDOWN; }

    @Override
    public SpecialAttack fire(float originX, float originY, int power) {
        // The barrage starts at the bottom of the map, so the player's position is not needed.
        TextureRegion region = missileRegion != null
            ? missileRegion
            : AssetManager.getInstance().getTextureRegion("special_missile");
        return new MissileAttack(MISSILE_DAMAGE, region,
            LEVEL_COUNT[level - 1], LEVEL_WINDOW[level - 1], level >= 3);
    }
}
