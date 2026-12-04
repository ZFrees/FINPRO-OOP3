package com.Vanguard.frontend;

import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.bosses.Overlord;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.effects.BulletBurst;
import com.Vanguard.frontend.objects.effects.SummonAnimation;
import com.Vanguard.frontend.objects.effects.SummonTextures;
import com.Vanguard.frontend.objects.enemies.*;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.specials.BombWeapon;
import com.Vanguard.frontend.objects.specials.MissileAttack;
import com.Vanguard.frontend.objects.specials.MissileWeapon;
import com.Vanguard.frontend.objects.specials.SpecialAttack;
import com.Vanguard.frontend.objects.specials.SpecialWeapon;
import com.Vanguard.frontend.systems.BulletManager;
import com.Vanguard.frontend.systems.AssetManager;
import com.Vanguard.frontend.systems.ObjectFactory;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Player player;
    private List<Item> items;
    private BulletManager bulletManager;
    private List<SpecialAttack> specials;
    private final Rectangle tmpBounds = new Rectangle();

    //enemies
    private List<Enemy> enemies;

    private Texture fighterTexture;
    private Texture bettyTexture;
    private Texture bouncerTexture;
    private Texture homerTexture;
    private Texture overlordTexture;
    private SummonTextures summonTextures;   // shared by every summon animation

    private Texture playerTexture;
    private Texture missilesTexture;
    private Texture shotTexture;
    private Texture sprayTexture;
    private Texture straightTexture;
    private Texture specialTexture;
    private Texture specialExplosionTexture;

    @Override
    public void create() {
        batch = new SpriteBatch();
        specials = new ArrayList<>();
        items = new ArrayList<>();

        AssetManager.getInstance().init();

        playerTexture = AssetManager.getInstance().getTexture("player.png");
        missilesTexture = AssetManager.getInstance().getTexture("item.png");
        shotTexture = AssetManager.getInstance().getTexture("vulcan.png");
        sprayTexture = AssetManager.getInstance().getTexture("bullet_spray.png");
        specialTexture = AssetManager.getInstance().getTexture("dih.png");
        straightTexture = AssetManager.getInstance().getTexture("bullet_straight.png");
        specialExplosionTexture = AssetManager.getInstance().getTexture("dih_explosion.png");

        bulletManager = new BulletManager(batch, sprayTexture, sprayTexture);
        bulletManager.registerTexture("straight", straightTexture);

        //For later use in level manager, this is how to add items, players, and enemies into the simualtion
        // Special weapons are injected into the player; add new ones to this list.
        Texture missileTexture = AssetManager.getInstance().getTexture("missile.png");
        List<SpecialWeapon> specialWeapons = List.of(
            new BombWeapon(batch, specialTexture, specialExplosionTexture),
            new MissileWeapon(batch, missileTexture)
        );
        player = ObjectFactory.spawnPlayer(20, 1, 300f, batch, playerTexture, sprayTexture, specialWeapons);
        items.add(new Item(240f, 400f, 16f, 16f, 250f, batch, null, ItemType.MISSILE));
        items.add(new Item(320f, 400f, 16f, 16f, 150f, batch, null, ItemType.SHOTPATT));

        //Enemies for the moment, later moved to level manager
        enemies = new ArrayList<>();
        fighterTexture = AssetManager.getInstance().getTexture("Fighter.png");
        bettyTexture = AssetManager.getInstance().getTexture("Betty.png");
        bouncerTexture = AssetManager.getInstance().getTexture("Bouncer.png");
        homerTexture = AssetManager.getInstance().getTexture("Homer.png");
        overlordTexture = AssetManager.getInstance().getTexture("Overlord.png");
        summonTextures = new SummonTextures();

        float fighterWidth = 36f;    // matches the width in Fighter's constructor
        float fighterHeight = 36f;
        float spawnX = (Gdx.graphics.getWidth() - fighterWidth) / 4f;
        float spawnY = Gdx.graphics.getHeight() - fighterHeight;
    }

    /** Creates a fighter that is summoned in. Any other Enemy type is summoned the same way. */
    private void spawnFighter(float x, float y) {
        Fighter fighter = ObjectFactory.createFighter(x, y, "Fighter", 20, batch, fighterTexture);
        fighter.startSummon(new SummonAnimation(summonTextures));
        enemies.add(fighter);
    }

    private void spawnBetty(float x, float y) {
        Betty betty = ObjectFactory.createBetty(x, y, "Betty", 250, batch, bettyTexture);
        betty.startSummon(new SummonAnimation(summonTextures));
        enemies.add(betty);
    }

    private void spawnBouncer(float x, float y) {
        Bouncer bouncer = ObjectFactory.createBouncer(x, y, "Bouncer", 40, batch, bouncerTexture);
        bouncer.startSummon(new SummonAnimation(summonTextures));
        enemies.add(bouncer);
    }

    private void spawnHomer(float x, float y) {
        Homer homer = ObjectFactory.createHomer(x, y, "Homer", 40, batch, homerTexture);
        homer.startSummon(new SummonAnimation(summonTextures));
        enemies.add(homer);
    }

    private void spawnOverlord(float x, float y) {
        Overlord overlord = ObjectFactory.createOverlord((Gdx.graphics.getWidth() - 96f) / 2f, Gdx.graphics.getHeight() - 96f,
            batch, overlordTexture, player, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        overlord.startSummon(new SummonAnimation(summonTextures));
        enemies.add(overlord);
    }

    private void spawnBouncerAtTopCorner() {
        float screenW = Gdx.graphics.getWidth();
        float screenH = Gdx.graphics.getHeight();
        float size = 36f;                 // Bouncer's width and height
        float margin = 10f;               // gap from the screen edge
        float spread = 60f;               // how far from the exact corner it may land

        boolean left = MathUtils.randomBoolean();

        float x = left
            ? margin + MathUtils.random(0f, spread)
            : screenW - size - margin - MathUtils.random(0f, spread);
        float y = screenH - size - margin - MathUtils.random(0f, spread);

        spawnBouncer(x, y);
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        float delta = Gdx.graphics.getDeltaTime();

        // TEMP debug: E = level up, Q = level down (remove once power-up items work)
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) player.setPower(player.getPower() + 1);
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) player.setPower(player.getPower() - 1);
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) player.switchWeapon();
        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) player.switchSpecial();
        // TEMP debug: F = summon another fighter at a random spot
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            spawnFighter(MathUtils.random(40f, Gdx.graphics.getWidth() - 76f), Gdx.graphics.getHeight() - 120f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
            spawnBouncerAtTopCorner();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
            spawnBetty(MathUtils.random(40f, Gdx.graphics.getWidth() - 76f), Gdx.graphics.getHeight() - 120f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) {
            spawnOverlord(MathUtils.random(40f, Gdx.graphics.getWidth() - 76f), Gdx.graphics.getHeight() - 30f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) {
            spawnHomer(MathUtils.random(40f, Gdx.graphics.getWidth() - 76f), Gdx.graphics.getHeight() - 30f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            items.add(new Item(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() - 40f,
                16f, 16f, 40f, batch, null, ItemType.SHOTPATT));
        }

        Rectangle playerBounds = new Rectangle(
            player.getX(), player.getY(),
            playerTexture.getWidth(), playerTexture.getHeight()
        );

        Iterator<Item> itemIterator = items.iterator();
        while (itemIterator.hasNext()) {
            Item currentItem = itemIterator.next();
            currentItem.update(delta);

            Rectangle itemBounds = new Rectangle(
                currentItem.getX(), currentItem.getY(),
                currentItem.getWidth(), currentItem.getHeight()
            );

            if (!currentItem.isDestroyed() && playerBounds.overlaps(itemBounds)) {
                if (currentItem.getItemType() == ItemType.SHOTPATT) {
                    player.switchWeapon();
                } else if (currentItem.getItemType() == ItemType.MISSILE) {
                    player.setPower(player.getPower() + 1);
                }
                currentItem.destroy();
            }

            if (currentItem.isDestroyed()) {
                itemIterator.remove();
            }
        }

        // player bullets vs fighters
        for (Bullet b : bulletManager.getPlayerActive()) {
            if (!b.isActive()) continue;
            for (Enemy f : enemies) {
                if (f.isDestroyed() || f.isSummoning()) continue;
                if (Intersector.overlapConvexPolygons(b.getCoreHitbox(), f.getShotHitbox())) {
                    boolean killed = f.takeDamage(b.getDamage());
                    if (killed) player.addScore((int) f.getScoreValue());
                    bulletManager.explode(b);
                    break;
                }
            }
        }

        // specials: advance them, then check missile hits against enemies
        for (SpecialAttack s : specials) s.update(delta);
        for (SpecialAttack s : specials) {
            if (!(s instanceof MissileAttack barrage)) continue;
            for (MissileAttack.Missile m : barrage.getMissiles()) {
                if (!m.isFlying()) continue;
                for (Enemy f : enemies) {
                    if (f.isDestroyed() || f.isSummoning()) continue;
                    tmpBounds.set(f.getX(), f.getY(), f.getWidth(), f.getHeight());
                    if (m.getBounds().overlaps(tmpBounds)) {
                        if (f.takeDamage(barrage.getDamage())) player.addScore((int) f.getScoreValue());
                        m.destroy();
                        break;
                    }
                }
            }
        }

        // enemy bullets vs player
        for (Bullet b : bulletManager.getEnemyActive()) {
            if (!b.isActive()) continue;
            if (player.isAlive() && Intersector.overlapConvexPolygons(b.getCoreHitbox(), player.getCoreHitbox())) {
                player.takeDamage(b.getDamage());
                bulletManager.explode(b);
            }
        }

        // collision between enemy and player
        // note: later on, this only occurs with skyborne enemies
        if (player.isAlive()) {
            for (Enemy e : enemies) {
                if (e.isDestroyed() || e.isSummoning() || !e.isCollidable()) continue;
                if (!e.isDamageable()) continue;   // see note below

                if (Intersector.overlapConvexPolygons(player.getCoreHitbox(), e.getCoreHitbox())) {
                    int playerHp = player.getHp();
                    int enemyHp = e.getHp();

                    boolean enemyKilled = e.takeDamage(playerHp);
                    player.takeDamage(enemyHp);

                    if (enemyKilled) player.addScore((int) e.getScoreValue());
                    if (!player.isAlive()) break;
                }
            }
        }

        //Iterator for enemies
        for (Enemy f : enemies) {
            f.update(delta);
            if (!f.isSummoning() && f.canShoot(delta)) f.shootBullet(bulletManager);
        }
        enemies.removeIf(f -> f.isDestroyed() || f.isOffScreen(Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));

        if (player.isAlive()) {
            player.update(delta);
            player.shootBullet(bulletManager);
        }

        batch.begin();
        player.render();

        for (Item currentItem : items) {
            Texture textureToDraw = (currentItem.getItemType() == ItemType.SHOTPATT)
                ? shotTexture
                : missilesTexture;
            batch.draw(textureToDraw, currentItem.getX(), currentItem.getY(),
                currentItem.getWidth(), currentItem.getHeight());
        }

        bulletManager.update(delta, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        SpecialAttack newSpecial = player.shootSpecial();
        if (newSpecial != null) {
            specials.add(newSpecial);
        }

        bulletManager.render();

        for (SpecialAttack special : specials) {
            special.render();
        }

        //For enemies & bullet hit asw
        for (Enemy f : enemies) f.render();
        bulletManager.renderEffects();
        batch.end();

        specials.removeIf(SpecialAttack::isFinished);
    }

    @Override
    public void dispose() {
        batch.dispose();
        playerTexture.dispose();
        missilesTexture.dispose();
        shotTexture.dispose();
        sprayTexture.dispose();
        straightTexture.dispose();
        specialTexture.dispose();
        specialExplosionTexture.dispose();
        summonTextures.dispose();
        BulletBurst.dispose();
    }
}
