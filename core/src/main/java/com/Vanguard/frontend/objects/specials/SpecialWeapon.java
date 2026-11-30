package com.Vanguard.frontend.objects.specials;

/**
 * A special weapon the player can equip. The Player only knows this interface:
 * concrete weapons (BombWeapon, MissileWeapon, ...) are injected from outside.
 */
public interface SpecialWeapon {
    String getName();

    /** Seconds the player must wait between two uses of this weapon. */
    float getCooldown();

    /**
     * Creates the attack.
     * @param originX centre of the player's nose, in world coordinates
     * @param originY top of the player's sprite
     * @param power   the player's current power level
     */
    SpecialAttack fire(float originX, float originY, int power);
}
