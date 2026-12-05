package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.systems.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** First special: a bomb that flies up, then explodes. */
public class BombWeapon implements SpecialWeapon {
    private static final float COOLDOWN = 3f;
    private static final float BOMB_SPEED = 60f;
    /** Damage per power level. Skala Djito = 10x skala lama Jaysen (power * 5 -> power * 50). */
    private static final int DAMAGE_PER_POWER = 50;

    private final TextureRegion bombRegion;
    private final TextureRegion explosionRegion;

    /** Memakai aset "special_dih" dan "special_dih_explosion" yang didaftarkan AssetManager. */
    public BombWeapon() {
        this((TextureRegion) null, (TextureRegion) null);
    }

    public BombWeapon(Texture bombTexture, Texture explosionTexture) {
        this(bombTexture != null ? new TextureRegion(bombTexture) : null,
            explosionTexture != null ? new TextureRegion(explosionTexture) : null);
    }

    public BombWeapon(TextureRegion bombRegion, TextureRegion explosionRegion) {
        this.bombRegion = bombRegion;
        this.explosionRegion = explosionRegion;
    }

    @Override public String getName() { return "Bomb"; }
    @Override public float getCooldown() { return COOLDOWN; }

    @Override
    public SpecialAttack fire(float originX, float originY, int power) {
        AssetManager assets = AssetManager.getInstance();
        TextureRegion bomb = bombRegion != null ? bombRegion : assets.getTextureRegion("special_dih");
        TextureRegion blast = explosionRegion != null ? explosionRegion : assets.getTextureRegion("special_dih_explosion");
        return new BombAttack(power * DAMAGE_PER_POWER, BOMB_SPEED, originX, originY, bomb, blast);
    }
}
