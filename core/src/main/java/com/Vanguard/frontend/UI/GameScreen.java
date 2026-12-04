package com.Vanguard.frontend.UI;

import com.Vanguard.frontend.Main;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.effects.SummonAnimation;
import com.Vanguard.frontend.objects.effects.SummonTextures;
import com.Vanguard.frontend.objects.enemies.Betty;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.Vanguard.frontend.objects.enemies.Fighter;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.specials.BackupAttack;
import com.Vanguard.frontend.objects.specials.BackupWeapon;
import com.Vanguard.frontend.objects.specials.BombWeapon;
import com.Vanguard.frontend.objects.specials.MissileAttack;
import com.Vanguard.frontend.objects.specials.MissileWeapon;
import com.Vanguard.frontend.objects.specials.SpecialAttack;
import com.Vanguard.frontend.objects.specials.SpecialWeapon;
import com.Vanguard.frontend.systems.AssetManager;
import com.Vanguard.frontend.systems.BulletManager;
import com.Vanguard.frontend.systems.ObjectFactory;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The gameplay screen. ESC toggles the pause menu: while paused the world is still drawn
 * (frozen) behind the menu, but nothing is updated.
 */
public class GameScreen extends ScreenAdapter {

    private final Main game;
    private final SpriteBatch batch;
    private final PauseMenu pauseMenu;
    private boolean paused = false;

    // reserved for a future "CONTINUE" button on a main menu (see saveGame())
    private final boolean continueGame;

    private Player player;
    private List<Item> items;
    private BulletManager bulletManager;
    private List<SpecialAttack> specials;
    private final Rectangle tmpBounds = new Rectangle();

    //enemies
    private List<Enemy> enemies;

    private Texture fighterTexture;
    private Texture bettyTexture;
    private SummonTextures summonTextures;   // shared by every summon animation

    private Texture playerTexture;
    private Texture missilesTexture;
    private Texture shotTexture;

    public GameScreen(Main game, boolean continueGame) {
        this.game = game;
        this.continueGame = continueGame;
        this.batch = game.getBatch();

        pauseMenu = new PauseMenu(
            new PauseMenu.PauseActions() {

                @Override
                public void resume() {
                    paused = false;
                }

                @Override
                public void save() {
                    saveGame();
                }

                @Override
                public void mainMenu() {
                    //To be added
                }

//
//                public void mainMenu() {
//                    game.setScreen(new com.Vanguard.frontend.UI.GameScreen(game));
//                    dispose();
//                }

                @Override
                public void exit() {
                    Gdx.app.exit();
                }
            }
        );

        createWorld();
    }

    /** Builds everything that used to be created in Main.create(). */
    private void createWorld() {
        specials = new ArrayList<>();
        items = new ArrayList<>();

        AssetManager assets = AssetManager.getInstance();
        playerTexture = assets.getTexture("player.png");
        missilesTexture = assets.getTexture("item.png");
        shotTexture = assets.getTexture("vulcan.png");
        Texture sprayTexture = assets.getTexture("bullet_spray.png");
        Texture specialTexture = assets.getTexture("dih.png");
        Texture straightTexture = assets.getTexture("bullet_straight.png");
        Texture specialExplosionTexture = assets.getTexture("dih_explosion.png");
        Texture missileTexture = assets.getTexture("missile.png");
        Texture casTexture = assets.getTexture("cas.png");
        Texture casMissileTexture = assets.getTexture("backup.png");

        summonTextures = new SummonTextures();   // created here because the Backup special uses it too

        bulletManager = new BulletManager(batch, sprayTexture, sprayTexture);
        bulletManager.registerTexture("straight", straightTexture);

        //For later use in level manager, this is how to add items, players, and enemies into the simualtion
        // Special weapons are injected into the player; add new ones to this list.
        List<SpecialWeapon> specialWeapons = List.of(
            new BombWeapon(batch, specialTexture, specialExplosionTexture),
            new MissileWeapon(batch, missileTexture),
            new BackupWeapon(batch, casTexture, casMissileTexture, summonTextures,
                () -> player, () -> enemies)   // looked up lazily: both are created after this list
        );
        player = ObjectFactory.spawnPlayer(20, 1, 400f, batch, playerTexture, sprayTexture, specialWeapons);
        items.add(new Item(240f, 400f, 16f, 16f, 250f, batch, null, ItemType.MISSILE));
        items.add(new Item(320f, 400f, 16f, 16f, 150f, batch, null, ItemType.SHOTPATT));

        //Enemies for the moment, later moved to level manager
        enemies = new ArrayList<>();
        fighterTexture = assets.getTexture("Fighter.png");
        bettyTexture = assets.getTexture("Betty.png");

        float fighterWidth = 36f;    // matches the width in Fighter's constructor
        float fighterHeight = 36f;
        float spawnX = (Gdx.graphics.getWidth() - fighterWidth) / 4f;
        float spawnY = Gdx.graphics.getHeight() - fighterHeight;

        spawnFighter(spawnX, spawnY);
        spawnBetty(380, 400);
    }

    /** Creates a fighter that is summoned in. Any other Enemy type is summoned the same way. */
    private void spawnFighter(float x, float y) {
        Fighter fighter = ObjectFactory.createFighter(x, y, "Fighter", 50, batch, fighterTexture);
        fighter.startSummon(new SummonAnimation(summonTextures));
        enemies.add(fighter);
    }

    private void spawnBetty(float x, float y) {
        Betty betty = ObjectFactory.createBetty(x, y, "Betty", 250, batch, bettyTexture);
        betty.startSummon(new SummonAnimation(summonTextures));
        enemies.add(betty);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
        }

        if (!paused) {
            update(delta);
        }

        draw();

        if (paused) {
            pauseMenu.render();   // overlay on top of the frozen frame
        }
    }

    private void update(float delta) {
        // TEMP debug: E = level up, Q = level down (remove once power-up items work)
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) player.setPower(player.getPower() + 1);
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) player.setPower(player.getPower() - 1);
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) player.switchWeapon();
        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) player.switchSpecial();
        // TEMP debug: F = summon another fighter at a random spot
        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            spawnFighter(MathUtils.random(40f, Gdx.graphics.getWidth() - 76f), Gdx.graphics.getHeight() - 120f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            spawnBetty(MathUtils.random(40f, Gdx.graphics.getWidth() - 76f), Gdx.graphics.getHeight() - 120f);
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

        // player bullets vs enemies
        for (Bullet b : bulletManager.getPlayerActive()) {
            if (!b.isActive()) continue;
            for (Enemy f : enemies) {
                if (f.isDestroyed() || f.isSummoning()) continue;
                if (Intersector.overlapConvexPolygons(b.getCoreHitbox(), f.getShotHitbox())) {
                    boolean killed = f.takeDamage(b.getDamage());
                    if (killed) player.addScore((int) f.getScoreValue());
                    b.destroy();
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

        // Backup plane's homing missiles vs enemies
        for (SpecialAttack s : specials) {
            if (!(s instanceof BackupAttack backup)) continue;
            for (BackupAttack.Missile m : backup.getMissiles()) {
                if (!m.isFlying()) continue;
                for (Enemy f : enemies) {
                    if (f.isDestroyed() || f.isSummoning()) continue;
                    tmpBounds.set(f.getX(), f.getY(), f.getWidth(), f.getHeight());
                    if (m.getBounds().overlaps(tmpBounds)) {
                        if (f.takeDamage(backup.getDamage())) player.addScore((int) f.getScoreValue());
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
                b.destroy();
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

        bulletManager.update(delta, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        SpecialAttack newSpecial = player.shootSpecial();
        if (newSpecial != null) {
            specials.add(newSpecial);
        }
        specials.removeIf(SpecialAttack::isFinished);
    }

    private void draw() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        batch.begin();
        player.render();

        for (Item currentItem : items) {
            Texture textureToDraw = (currentItem.getItemType() == ItemType.SHOTPATT)
                ? shotTexture
                : missilesTexture;
            batch.draw(textureToDraw, currentItem.getX(), currentItem.getY(),
                currentItem.getWidth(), currentItem.getHeight());
        }

        bulletManager.render();

        for (SpecialAttack special : specials) {
            special.render();
        }

        //For enemies asw
        for (Enemy f : enemies) f.render();
        batch.end();
    }

    private void saveGame() {
        Gdx.app.getPreferences("GalacticVanguard")
            .putBoolean("hasSave", true)
            .flush();

        System.out.println("GAME SAVED!");
    }

    @Override
    public void dispose() {
        pauseMenu.dispose();
        summonTextures.dispose();
        // The batch and the textures from AssetManager are owned by Main / AssetManager.
    }
}
