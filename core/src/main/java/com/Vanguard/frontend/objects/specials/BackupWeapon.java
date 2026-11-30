package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.effects.SummonTextures;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.Collection;
import java.util.function.Supplier;

/**
 * Third special: summons a red support plane that follows the player for 30 seconds and shoots
 * homing missiles at nearby enemies, then flies off the top of the screen.
 *
 * The plane needs to know who to follow and who to shoot. Both are passed as suppliers (not as
 * objects) because the player is created after the weapon list and the enemy list can change,
 * so they are looked up each time they are needed.
 */
public class BackupWeapon implements SpecialWeapon {
    // The plane stays 30 s plus its summon/exit time (~33 s). Keeping the cooldown above that
    // means a second plane can never appear while the first one is still flying.
    private static final float COOLDOWN = 35f;
    private static final int MISSILE_DAMAGE = 20;

    private final SpriteBatch batch;
    private final Texture planeTexture;
    private final Texture missileTexture;
    private final SummonTextures summonTextures;
    private final Supplier<? extends GameObject> anchor;
    private final Supplier<? extends Collection<? extends Enemy>> targets;

    public BackupWeapon(SpriteBatch batch, Texture planeTexture, Texture missileTexture,
                        SummonTextures summonTextures,
                        Supplier<? extends GameObject> anchor,
                        Supplier<? extends Collection<? extends Enemy>> targets) {
        this.batch = batch;
        this.planeTexture = planeTexture;
        this.missileTexture = missileTexture;
        this.summonTextures = summonTextures;
        this.anchor = anchor;
        this.targets = targets;
    }

    @Override public String getName() { return "Backup"; }
    @Override public float getCooldown() { return COOLDOWN; }

    @Override
    public SpecialAttack fire(float originX, float originY, int power) {
        return new BackupAttack(MISSILE_DAMAGE, batch, planeTexture, missileTexture, summonTextures,
            originX, originY, anchor, targets);
    }
}
