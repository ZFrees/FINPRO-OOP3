package com.Vanguard.frontend.objects.specials;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** First special: a bomb that flies up, then explodes. */
public class BombWeapon implements SpecialWeapon {
    private static final float COOLDOWN = 3f;
    private static final float BOMB_SPEED = 60f;

    private final SpriteBatch batch;
    private final Texture bombTexture;
    private final Texture explosionTexture;

    public BombWeapon(SpriteBatch batch, Texture bombTexture, Texture explosionTexture) {
        this.batch = batch;
        this.bombTexture = bombTexture;
        this.explosionTexture = explosionTexture;
    }

    @Override public String getName() { return "Bomb"; }
    @Override public float getCooldown() { return COOLDOWN; }

    @Override
    public SpecialAttack fire(float originX, float originY, int power) {
        return new BombAttack(power, BOMB_SPEED, originX, originY, batch, bombTexture, explosionTexture);
    }
}
