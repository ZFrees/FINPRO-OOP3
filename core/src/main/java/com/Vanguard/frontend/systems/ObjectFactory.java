package com.Vanguard.frontend.systems;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.bosses.*;
import com.Vanguard.frontend.objects.effects.SummonAnimation;
import com.Vanguard.frontend.objects.effects.BulletBurst;
import com.Vanguard.frontend.objects.effects.SummonTextures;
import com.Vanguard.frontend.objects.enemies.Betty;
import com.Vanguard.frontend.objects.enemies.Bunker;
import com.Vanguard.frontend.objects.enemies.Bouncer;
import com.Vanguard.frontend.objects.enemies.Fighter;
import com.Vanguard.frontend.objects.enemies.Cruiser;
import com.Vanguard.frontend.objects.enemies.Gunship;
import com.Vanguard.frontend.objects.enemies.Homer;
import com.Vanguard.frontend.objects.enemies.Interceptor;
import com.Vanguard.frontend.objects.enemies.Tank;
import com.Vanguard.frontend.objects.specials.SpecialWeapon;
import java.util.List;
import java.util.function.Supplier;

import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.Vanguard.frontend.objects.enemies.ItemBox;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.items.ItemType;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class ObjectFactory {
    private static Player currentPlayer;
    private static SummonTextures summonTextures;   // satu instance dipakai semua animasi summon

    public static Player spawnPlayer(int hp, int power, float speed, SpriteBatch batch, Texture texture,
                                     Texture bulletTexture, List<SpecialWeapon> specialWeapons) {
        Player player = new Player(hp, power, speed, batch, texture, bulletTexture, specialWeapons);
        currentPlayer = player;
        return player;
    }

    public static Bullet spawnEnemyBullet(float x, float y, int power, float speed, SpriteBatch batch, Texture texture, BulletType bulletType) {
        BulletType resolvedType = (bulletType != null) ? bulletType : BulletType.BRATHA;
        String key = resolveBulletSpriteKey(resolvedType, false);
        Texture sprite = AssetManager.getInstance().loadTexture(key);
        Bullet bullet = new Bullet(x, y, power, speed, batch, (texture != null) ? texture : sprite, resolvedType);
        if (sprite != null) {
            bullet.setSprite(sprite);
        }
        return bullet;
    }

    public static Bullet spawnPlayerBullet(float x, float y, int power, float speed, SpriteBatch batch, Texture texture, BulletType bulletType) {
        BulletType resolvedType = (bulletType != null) ? bulletType : BulletType.VULCAN;
        return new Bullet(x, y, power, speed, batch, texture, resolvedType);
    }

    public static Item spawnItem(float x, float y, float speed, SpriteBatch batch, Texture texture, ItemType itemType) {
        Item item = new Item(x, y, speed, batch, texture, itemType);
        if (currentPlayer != null) {
            item.attachPlayerMagnet(currentPlayer);
        }
        return item;
    }

    public static Player createPlayer(float x, float y, String name, int hp, int power, int spellCards) {
        return createPlayer(x, y, name, hp, power, spellCards, "player_vulcan");
    }

    public static Player createPlayer(float x, float y, String name, int hp, int power, int spellCards, String spriteKey) {
        Player player = new Player(x, y, name, hp, power, spellCards);
        String key = (spriteKey != null && !spriteKey.isBlank()) ? spriteKey : "player_vulcan";
        AssetManager assets = AssetManager.getInstance();

        Animation<TextureRegion> anim = assets.getAnimation(key);
        if (anim != null) {
            player.setAnimation(anim);
            TextureRegion firstFrame = anim.getKeyFrame(0f);
            if (firstFrame != null) {
                player.setWidth(firstFrame.getRegionWidth());
                player.setHeight(firstFrame.getRegionHeight());
            }
        } else {
            TextureRegion region = assets.getTextureRegion(key);
            if (region != null) {
                player.setSprite(region);
                player.setWidth(region.getRegionWidth());
                player.setHeight(region.getRegionHeight());
            }
        }
        currentPlayer = player;
        return player;
    }

    public static Enemy createEnemy(float x, float y, String name, int hp) {
        return createEnemy(x, y, name, hp, 100L, "air_force_1");
    }

    public static Enemy createEnemy(float x, float y, String name, int hp, String assetKey) {
        return createEnemy(x, y, name, hp, 100L, assetKey);
    }

    public static Enemy createEnemy(float x, float y, String name, int hp, long scoreValue, String assetKey) {
        Enemy enemy = new Enemy(x, y, name, hp, scoreValue);
        String key = (assetKey != null && !assetKey.isBlank()) ? assetKey : "air_force_1";
        AssetManager assets = AssetManager.getInstance();

        Animation<TextureRegion> anim = assets.getAnimation(key);
        if (anim != null) {
            enemy.setAnimation(anim);
            TextureRegion firstFrame = anim.getKeyFrame(0f);
            if (firstFrame != null) {
                enemy.setWidth(firstFrame.getRegionWidth());
                enemy.setHeight(firstFrame.getRegionHeight());
            }
        } else {
            TextureRegion region = assets.getTextureRegion(key);
            if (region == null) {
                region = assets.getTextureRegion("air_force_1");
            }
            if (region != null) {
                enemy.setSprite(region);
                enemy.setWidth(region.getRegionWidth());
                enemy.setHeight(region.getRegionHeight());
            }
        }
        return enemy;
    }

    // ---- Musuh & boss branch Djito (sprite diambil dari AssetManager, target = player saat ini) ----

    /** Texture summon dibuat lazy (butuh konteks GL) dan dipakai bersama. */
    public static SummonTextures getSummonTextures() {
        if (summonTextures == null) summonTextures = new SummonTextures();
        return summonTextures;
    }

    public static SummonAnimation createSummonAnimation() {
        return new SummonAnimation(getSummonTextures());
    }

    public static Fighter createFighter(float x, float y, String name, int hp) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Fighter.png");
        return new Fighter(x, y, name, hp, null, tex, currentPlayer);
    }

    // ---- Musuh baru (sprite dari aset Jaysen: AirForces / Artillery) ----

    /** Ukuran tampilan sprite dengan lebar {@code targetWidth} dan rasio asli dipertahankan. */
    private static float[] spriteSize(String key, float targetWidth) {
        TextureRegion region = AssetManager.getInstance().getTextureRegion(key);
        if (region == null || region.getRegionWidth() <= 0) return new float[] { targetWidth, targetWidth };
        return new float[] { targetWidth, targetWidth * region.getRegionHeight() / region.getRegionWidth() };
    }

    private static void applySprite(Enemy enemy, String key) {
        AssetManager assets = AssetManager.getInstance();
        TextureRegion region = assets.getTextureRegion(key);
        if (region == null) region = assets.getTextureRegion("air_force_1");
        if (region != null) enemy.setSprite(region);
    }

    public static Interceptor createInterceptor(float x, float y, String name, int hp) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Interceptor.png");
        return new Interceptor(x, y, name, hp, null, tex, currentPlayer);
    }

    public static Gunship createGunship(float x, float y, String name, int hp) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Gunship.png");
        return new Gunship(x, y, name, hp, null, tex, currentPlayer);
    }

    public static Cruiser createCruiser(float x, float y, String name, int hp) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Cruiser.png");
        return new Cruiser(x, y, name, hp, null, tex, currentPlayer);
    }

    public static Tank createTank(float x, float y, String name, int hp) {
        float[] s = spriteSize(Tank.SPRITE_KEY, Tank.DISPLAY_WIDTH);
        Tank e = new Tank(x, y, s[0], s[1], name, hp, currentPlayer);
        applySprite(e, Tank.SPRITE_KEY);
        return e;
    }

    public static Homer createHomer(float x, float y, String name, int hp) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Homer.png");
        return new Homer(x, y, name, hp, null, tex, currentPlayer);
    }

    public static Bunker createBunker(float x, float y, String name, int hp) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Bunker.png");
        return new Bunker(x, y, name, hp, null, tex, currentPlayer);
    }

    public static Betty createBetty(float x, float y, String name, int hp) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Betty.png");
        return new Betty(x, y, name, hp, null, tex, currentPlayer);
    }

    public static Bouncer createBouncer(float x, float y, String name, int hp) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Bouncer.png");
        return new Bouncer(x, y, name, hp, null, tex);
    }

    public static Overlord createOverlord(float x, float y, GameObject target, float screenW, float screenH) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Overlord.png");
        return new Overlord(x, y, null, tex, target, screenW, screenH);
    }

    public static Dreadnought createDreadnought(float x, float y, float screenW, float screenH) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Dreadnought.png");
        return new Dreadnought(x, y, null, tex, screenW, screenH);
    }

    public static Aethelgard createAethelgard(float x, float y, GameObject target, float screenW, float screenH) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/Aethelgard.png");
        return new Aethelgard(x, y, null, tex, target, screenW, screenH);
    }

    public static SkyFortress createSkyFortress(float x, float y, float screenW, float screenH) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/SkyFortress.png");
        return new SkyFortress(x, y, null, tex, screenW, screenH);
    }

    public static LostVanguard createLostVanguard(float x, float y, GameObject target, float screenW, float screenH, Supplier<List<Bullet>> playerBullets) {
        Texture tex = AssetManager.getInstance().getTexture("Enemy/LostVanguard.png");
        return new LostVanguard(x, y, null, tex, target, screenW, screenH, playerBullets);
    }


    public static ItemBox createItemBox(float x, float y, boolean isMissileBoxM) {
        return new ItemBox(x, y, isMissileBoxM);
    }

    public static Item createItem(float x, float y, ItemType itemType) {
        Item item = new Item(x, y, itemType);
        if (currentPlayer != null) {
            item.attachPlayerMagnet(currentPlayer);
        }
        return item;
    }

    public static Bullet createEnemyBullet(float x, float y, int damage, String spriteKey) {
        return createEnemyBullet(x, y, damage, BulletType.BRATHA, spriteKey);
    }

    public static Bullet createEnemyBullet(float x, float y, int damage) {
        return createEnemyBullet(x, y, damage, BulletType.BRATHA, "missile_bullet");
    }

    public static Bullet createEnemyBullet(float x, float y, int damage, BulletType bulletType, String spriteKey) {
        BulletType resolvedType = (bulletType != null) ? bulletType : BulletType.BRATHA;
        String key = (spriteKey != null && !spriteKey.isBlank()) ? spriteKey : resolveBulletSpriteKey(resolvedType, false);
        TextureRegion sprite = resolveRegionOrTexture(key);
        Bullet bullet = new Bullet(x, y, 0f, resolvedType, damage);
        if (sprite != null) {
            bullet.setSprite(sprite);
        }
        return bullet;
    }

    public static Bullet createPlayerBullet(float x, float y, int damage, String spriteKey) {
        return createPlayerBullet(x, y, damage, BulletType.VULCAN, spriteKey);
    }

    public static Bullet createPlayerBullet(float x, float y, int damage) {
        return createPlayerBullet(x, y, damage, BulletType.VULCAN, "bullet_vulcan");
    }

    public static Bullet createPlayerBullet(float x, float y, int damage, BulletType bulletType, String spriteKey) {
        BulletType resolvedType = (bulletType != null) ? bulletType : BulletType.VULCAN;
        String key = (spriteKey != null && !spriteKey.isBlank()) ? spriteKey : resolveBulletSpriteKey(resolvedType, true);
        TextureRegion sprite = resolveRegionOrTexture(key);
        Bullet bullet = new Bullet(x, y, resolvedType, damage);
        if (sprite != null) {
            bullet.setSprite(sprite);
        }
        return bullet;
    }

    private static TextureRegion resolveRegionOrTexture(String key) {
        AssetManager assets = AssetManager.getInstance();
        TextureRegion region = assets.getTextureRegion(key);
        if (region == null && key != null && key.toLowerCase().endsWith(".png")) {
            Texture tex = assets.loadTexture(key);
            if (tex != null) {
                region = new TextureRegion(tex);
            }
        }
        return region;
    }

    private static String resolveBulletSpriteKey(BulletType bulletType, boolean isPlayer) {
        return switch (bulletType) {
            case VULCAN -> "bullet_vulcan";
            case LASER -> "bullet_laser";
            case PLASMA -> "item_bullet_plasma";
            case MISSILES -> "missile_bullet";
            case BOMBS -> "special_dih";
            case BRATHA, TOPHER -> isPlayer ? "bullet_vulcan" : "missile_bullet";
        };
    }

    public static Player getCurrentPlayer() {
        return currentPlayer;
    }

    public static void dispose() {
        currentPlayer = null;
        if (summonTextures != null) {
            summonTextures.dispose();
            summonTextures = null;
        }
        BulletBurst.dispose();
        HitFlashShader.dispose();
    }
}
