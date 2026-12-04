package com.Vanguard.frontend.systems;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.enemies.Betty;
import com.Vanguard.frontend.objects.enemies.Bouncer;
import com.Vanguard.frontend.objects.enemies.Fighter;
import com.Vanguard.frontend.objects.bosses.Overlord;
import com.Vanguard.frontend.objects.enemies.Homer;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.Collidable;
import com.Vanguard.frontend.objects.specials.SpecialWeapon;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.List;

public class ObjectFactory {
    private static Player currentPlayer;
    public static Player spawnPlayer(int hp, int power, float speed, SpriteBatch batch, Texture texture,
                                     Texture bulletTexture, List<SpecialWeapon> specialWeapons) {
        Player player = new Player(hp, power, speed, batch, texture, bulletTexture, specialWeapons);
        currentPlayer = player;
        return player;
    }

    //Speed only
    public static Bullet spawnEnemyBullet(float x, float y, int power, float speed, SpriteBatch batch, Texture texture, BulletType bulletType){
        String key = switch (bulletType) {
            case VULCAN -> "bullet_spray.png";

            //TBA (To be added)
            case LASER -> null;
            case PLASMA -> null;
            case MISSILES -> null;
            case BOMBS -> null;
            case BRATHA -> null;
            case TOPHER -> null;
        };
        Texture sprite = AssetManager.getInstance().loadTexture(key);
        Bullet bullet = new Bullet(x, y, power, speed, batch, texture, bulletType.BRATHA);
        bullet.setSprite(sprite);
        return bullet;
    }

    public static Fighter createFighter(float x, float y, String name, int hp, SpriteBatch batch, Texture texture) {
        Fighter fighter = new Fighter(x, y, name, hp, batch, texture, currentPlayer);
        return fighter;
    }

    public static Betty createBetty(float x, float y, String name, int hp, SpriteBatch batch, Texture texture) {
        Betty betty = new Betty(x, y, name, hp, batch, texture, currentPlayer);
        return betty;
    }

    public static Bouncer createBouncer(float x, float y, String name, int hp, SpriteBatch batch, Texture texture) {
        Bouncer bouncer = new Bouncer(x, y, name, hp, batch, texture);
        return bouncer;
    }

    public static Homer createHomer(float x, float y, String name, int hp, SpriteBatch batch, Texture texture) {
        Homer homer = new Homer(x, y, name, hp, batch, texture, currentPlayer);
        return homer;
    }

    public static Overlord createOverlord(float x, float y, SpriteBatch batch, Texture texture,
                                          GameObject target, float sw, float sh) {
        return new Overlord(x, y, batch, texture, target, sw, sh);
    }

    public static Bullet spawnPlayerBullet(float x, float y, int power, float speed, SpriteBatch batch, Texture texture, BulletType bulletType){
        Bullet bullet = new Bullet(x, y, power, speed, batch, texture, bulletType.VULCAN);
        return bullet;
    }

    public static Item spawnItem(float x, float y, float speed, SpriteBatch batch, Texture texture, ItemType itemType){
        Item item = new Item(x, y, speed, batch, texture, itemType.SHOTPATT);
        return item;
    }
}
