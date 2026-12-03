package com.Vanguard.frontend;

import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.effects.SummonAnimation;
import com.Vanguard.frontend.objects.effects.SummonTextures;
import com.Vanguard.frontend.objects.enemies.Betty;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.Vanguard.frontend.objects.enemies.Fighter;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.specials.BombWeapon;
import com.Vanguard.frontend.objects.specials.MissileAttack;
import com.Vanguard.frontend.objects.specials.MissileWeapon;
import com.Vanguard.frontend.objects.specials.SpecialAttack;

import com.Vanguard.frontend.Manager.GameSaveData;
import com.Vanguard.frontend.Manager.SaveManager;

import com.Vanguard.frontend.systems.AssetManager;
import com.Vanguard.frontend.systems.BulletManager;
import com.Vanguard.frontend.systems.ObjectFactory;
import com.Vanguard.frontend.systems.ScoreApi;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Main extends ApplicationAdapter {

    // Ukuran dunia game (tetap), tidak tergantung ukuran jendela
    public static final float WORLD_WIDTH = 640f;
    public static final float WORLD_HEIGHT = 480f;

    // Jeda (detik) setelah player mati sebelum kembali ke menu
    private static final float GAME_OVER_DELAY = 2f;

    private enum GameState {
        MENU,
        PLAYING,
        PAUSED
    }

    private GameState gameState = GameState.MENU;

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private Viewport viewport;
    private final Vector2 touchPoint = new Vector2();

    private Player player;
    private List<Item> items;
    private BulletManager bulletManager;
    private List<SpecialAttack> specials;
    private List<Enemy> enemies;

    private final Rectangle tmpBounds = new Rectangle();

    private Texture fighterTexture;
    private Texture bettyTexture;
    private SummonTextures summonTextures;

    private Texture playerTexture;
    private Texture missilesTexture;
    private Texture shotTexture;
    private Texture sprayTexture;
    private Texture straightTexture;
    private Texture specialTexture;
    private Texture specialExplosionTexture;

    private Texture menuTexture;
    private Texture pauseTexture;

    private final Rectangle startButton = new Rectangle();
    private final Rectangle loadButton = new Rectangle();
    private final Rectangle menuExitButton = new Rectangle();

    private final Rectangle resumeButton = new Rectangle();
    private final Rectangle saveButton = new Rectangle();
    private final Rectangle pauseExitButton = new Rectangle();

    // Skor online
    private ScoreApi scoreApi;
    private BitmapFont font;
    private String playerName = "Player"; // sementara, nanti bisa dari input nama
    private boolean scoreSubmitted = false;
    private float gameOverTimer = 0f;

    @Override
    public void create() {

        batch = new SpriteBatch();

        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);

        AssetManager.getInstance().init();

        playerTexture = AssetManager.getInstance().getTexture("player.png");
        missilesTexture = AssetManager.getInstance().getTexture("item.png");
        shotTexture = AssetManager.getInstance().getTexture("vulcan.png");
        sprayTexture = AssetManager.getInstance().getTexture("bullet_spray.png");
        specialTexture = AssetManager.getInstance().getTexture("dih.png");
        straightTexture = AssetManager.getInstance().getTexture("bullet_straight.png");
        specialExplosionTexture = AssetManager.getInstance().getTexture("dih_explosion.png");

        fighterTexture = AssetManager.getInstance().getTexture("Fighter.png");
        bettyTexture = AssetManager.getInstance().getTexture("Betty.png");

        menuTexture = new Texture(Gdx.files.internal("Menu_Utama.jpg"));
        pauseTexture = new Texture(Gdx.files.internal("Pause.png"));

        summonTextures = new SummonTextures();

        items = new ArrayList<>();
        enemies = new ArrayList<>();
        specials = new ArrayList<>();

        bulletManager = new BulletManager(batch, sprayTexture, sprayTexture);
        bulletManager.registerTexture("straight", straightTexture);

        font = new BitmapFont(); // font bawaan libGDX
        scoreApi = new ScoreApi();
        scoreApi.refreshLeaderboard();

        updateButtonPositions();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    private void updateButtonPositions() {

        float centerX = WORLD_WIDTH / 2f;

        startButton.set(centerX - 110, 260, 220, 55);
        loadButton.set(centerX - 110, 190, 220, 55);
        menuExitButton.set(centerX - 110, 120, 220, 55);

        resumeButton.set(centerX - 110, 270, 220, 55);
        saveButton.set(centerX - 110, 200, 220, 55);
        pauseExitButton.set(centerX - 110, 130, 220, 55);
    }

    private void initializeNewGame() {

        scoreSubmitted = false;
        gameOverTimer = 0f;

        player = ObjectFactory.spawnPlayer(
            20,
            1,
            400f,
            batch,
            playerTexture,
            sprayTexture,
            List.of(
                new BombWeapon(batch, specialTexture, specialExplosionTexture),
                new MissileWeapon(
                    batch,
                    AssetManager.getInstance().getTexture("missile.png")
                )
            )
        );

        items.clear();
        enemies.clear();
        specials.clear();

        bulletManager = new BulletManager(batch, sprayTexture, sprayTexture);
        bulletManager.registerTexture("straight", straightTexture);

        items.add(new Item(
            240f, 400f, 16f, 16f,
            250f, batch, null, ItemType.MISSILE
        ));

        items.add(new Item(
            320f, 400f, 16f, 16f,
            150f, batch, null, ItemType.SHOTPATT
        ));

        float fighterWidth = 36f;
        float fighterHeight = 36f;

        float spawnX = (WORLD_WIDTH - fighterWidth) / 4f;
        float spawnY = WORLD_HEIGHT - fighterHeight;

        spawnFighter(spawnX, spawnY);
        spawnBetty(380, 400);
    }

    private void spawnFighter(float x, float y) {

        Fighter fighter = ObjectFactory.createFighter(
            x, y, "Fighter", 50, batch, fighterTexture
        );

        fighter.startSummon(new SummonAnimation(summonTextures));
        enemies.add(fighter);
    }

    private void spawnBetty(float x, float y) {

        Betty betty = ObjectFactory.createBetty(
            x, y, "Betty", 250, batch, bettyTexture
        );

        betty.startSummon(new SummonAnimation(summonTextures));
        enemies.add(betty);
    }

    @Override
    public void render() {

        // Bersihkan seluruh jendela (termasuk bar di tepi)
        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // Terapkan viewport + proyeksi kamera ke batch
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);

        updateButtonPositions();

        switch (gameState) {

            case MENU:
                renderMenu();
                break;

            case PLAYING:
                if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                    gameState = GameState.PAUSED;
                    break;
                }

                renderGameplay();
                break;

            case PAUSED:
                renderPauseMenu();
                break;
        }
    }

    // Ubah posisi klik layar menjadi koordinat dunia game
    private Vector2 getTouchInWorld() {
        touchPoint.set(Gdx.input.getX(), Gdx.input.getY());
        return viewport.unproject(touchPoint);
    }

    private void renderLeaderboard() {

        float x = 20f;
        float y = WORLD_HEIGHT - 20f;

        font.draw(batch, "TOP SKOR", x, y);
        y -= 25f;

        String status = scoreApi.getStatus();

        if (!status.isEmpty()) {
            font.draw(batch, status, x, y);
            return;
        }

        List<ScoreApi.Entry> entries = scoreApi.getLeaderboard();

        for (int i = 0; i < entries.size(); i++) {

            ScoreApi.Entry entry = entries.get(i);

            font.draw(
                batch,
                (i + 1) + ". " + entry.name + "  " + entry.score,
                x, y
            );

            y -= 20f;
        }
    }

    private void renderMenu() {

        batch.begin();

        batch.draw(
            menuTexture,
            0, 0,
            WORLD_WIDTH,
            WORLD_HEIGHT
        );

        renderLeaderboard();

        batch.end();

        if (Gdx.input.justTouched()) {

            Vector2 touch = getTouchInWorld();
            float x = touch.x;
            float y = touch.y;

            if (startButton.contains(x, y)) {

                initializeNewGame();
                gameState = GameState.PLAYING;

            } else if (loadButton.contains(x, y)) {

                GameSaveData data = SaveManager.getInstance().loadGame();

                if (data != null) {
                    initializeNewGame();
                    restoreGame(data);
                    gameState = GameState.PLAYING;
                } else {
                    Gdx.app.log("Main", "Belum ada save game.");
                }

            } else if (menuExitButton.contains(x, y)) {

                Gdx.app.exit();
            }
        }
    }

    private void renderPauseMenu() {

        batch.begin();

        batch.draw(
            pauseTexture,
            0, 0,
            WORLD_WIDTH,
            WORLD_HEIGHT
        );

        batch.end();

        if (Gdx.input.justTouched()) {

            Vector2 touch = getTouchInWorld();
            float x = touch.x;
            float y = touch.y;

            if (resumeButton.contains(x, y)) {

                gameState = GameState.PLAYING;

            } else if (saveButton.contains(x, y)) {

                saveGame();
                scoreApi.refreshLeaderboard();
                gameState = GameState.MENU;

            } else if (pauseExitButton.contains(x, y)) {

                scoreApi.refreshLeaderboard();
                gameState = GameState.MENU;
            }
        }
    }

    private void renderGameplay() {

        float delta = Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            player.setPower(player.getPower() + 1);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            player.setPower(player.getPower() - 1);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            player.switchWeapon();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) {
            player.switchSpecial();
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            spawnFighter(
                MathUtils.random(40f, WORLD_WIDTH - 76f),
                WORLD_HEIGHT - 120f
            );
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            spawnBetty(
                MathUtils.random(40f, WORLD_WIDTH - 76f),
                WORLD_HEIGHT - 120f
            );
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            items.add(new Item(
                WORLD_WIDTH / 2f,
                WORLD_HEIGHT - 40f,
                16f, 16f, 40f,
                batch, null, ItemType.SHOTPATT
            ));
        }

        Rectangle playerBounds = new Rectangle(
            player.getX(),
            player.getY(),
            playerTexture.getWidth(),
            playerTexture.getHeight()
        );

        Iterator<Item> itemIterator = items.iterator();

        while (itemIterator.hasNext()) {

            Item currentItem = itemIterator.next();
            currentItem.update(delta);

            Rectangle itemBounds = new Rectangle(
                currentItem.getX(),
                currentItem.getY(),
                currentItem.getWidth(),
                currentItem.getHeight()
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

        for (Bullet b : bulletManager.getPlayerActive()) {

            if (!b.isActive()) continue;

            for (Enemy f : enemies) {

                if (f.isDestroyed() || f.isSummoning()) continue;

                if (Intersector.overlapConvexPolygons(
                    b.getCoreHitbox(), f.getShotHitbox())) {

                    boolean killed = f.takeDamage(b.getDamage());

                    if (killed) {
                        player.addScore((int) f.getScoreValue());
                    }

                    b.destroy();
                    break;
                }
            }
        }

        for (SpecialAttack s : specials) {
            s.update(delta);
        }

        for (SpecialAttack s : specials) {

            if (!(s instanceof MissileAttack barrage)) continue;

            for (MissileAttack.Missile m : barrage.getMissiles()) {

                if (!m.isFlying()) continue;

                for (Enemy f : enemies) {

                    if (f.isDestroyed() || f.isSummoning()) continue;

                    tmpBounds.set(
                        f.getX(), f.getY(),
                        f.getWidth(), f.getHeight()
                    );

                    if (m.getBounds().overlaps(tmpBounds)) {

                        if (f.takeDamage(barrage.getDamage())) {
                            player.addScore((int) f.getScoreValue());
                        }

                        m.destroy();
                        break;
                    }
                }
            }
        }

        for (Bullet b : bulletManager.getEnemyActive()) {

            if (!b.isActive()) continue;

            if (player.isAlive() && Intersector.overlapConvexPolygons(
                b.getCoreHitbox(), player.getCoreHitbox())) {

                player.takeDamage(b.getDamage());
                b.destroy();
            }
        }

        for (Enemy f : enemies) {

            f.update(delta);

            if (!f.isSummoning() && f.canShoot(delta)) {
                f.shootBullet(bulletManager);
            }
        }

        enemies.removeIf(f ->
            f.isDestroyed() ||
                f.isOffScreen(
                    (int) WORLD_WIDTH,
                    (int) WORLD_HEIGHT
                )
        );

        if (player.isAlive()) {
            player.update(delta);
            player.shootBullet(bulletManager);
        } else {
            handlePlayerDeath(delta);
        }

        batch.begin();

        player.render();

        for (Item currentItem : items) {

            Texture textureToDraw =
                currentItem.getItemType() == ItemType.SHOTPATT
                    ? shotTexture
                    : missilesTexture;

            batch.draw(
                textureToDraw,
                currentItem.getX(),
                currentItem.getY(),
                currentItem.getWidth(),
                currentItem.getHeight()
            );
        }

        bulletManager.update(
            delta,
            (int) WORLD_WIDTH,
            (int) WORLD_HEIGHT
        );

        SpecialAttack newSpecial = player.shootSpecial();

        if (newSpecial != null) {
            specials.add(newSpecial);
        }

        bulletManager.render();

        for (SpecialAttack special : specials) {
            special.render();
        }

        for (Enemy f : enemies) {
            f.render();
        }

        batch.end();

        specials.removeIf(SpecialAttack::isFinished);
    }

    // Kirim skor sekali saat player mati, lalu kembali ke menu setelah jeda
    private void handlePlayerDeath(float delta) {

        if (!scoreSubmitted) {
            scoreSubmitted = true;

            if (player.getScore() > 0) {
                scoreApi.submitScore(playerName, player.getScore());
            }
        }

        gameOverTimer += delta;

        if (gameOverTimer >= GAME_OVER_DELAY) {
            gameState = GameState.MENU;
        }
    }

    private void saveGame() {

        if (player == null) return;

        GameSaveData data = new GameSaveData();

        data.playerHp = player.getHp();
        data.playerPower = player.getPower();
        data.playerScore = player.getScore();

        data.playerX = player.getX();
        data.playerY = player.getY();

        data.playerWeapon = player.getWeapon();
        data.specialIndex = player.getSpecialIndex();

        for (Enemy enemy : enemies) {

            if (enemy.isDestroyed()) continue;

            GameSaveData.EnemySaveData enemyData =
                new GameSaveData.EnemySaveData();

            if (enemy instanceof Fighter) {
                enemyData.type = "Fighter";
            } else if (enemy instanceof Betty) {
                enemyData.type = "Betty";
            } else {
                continue;
            }

            enemyData.name = enemy.getName();
            enemyData.x = enemy.getX();
            enemyData.y = enemy.getY();
            enemyData.hp = enemy.getHp();
            enemyData.maxHp = enemy.getMaxHp();
            enemyData.scoreValue = enemy.getScoreValue();

            enemyData.shootTimer = enemy.getShootTimer();
            enemyData.shootDelay = enemy.getShootDelay();
            enemyData.shootInterval = enemy.getShootInterval();
            enemyData.maxShots = enemy.getMaxShots();
            enemyData.shotsFired = enemy.getShotsFired();

            data.enemies.add(enemyData);
        }

        for (Item item : items) {

            if (item.isDestroyed()) continue;

            GameSaveData.ItemSaveData itemData =
                new GameSaveData.ItemSaveData();

            itemData.type = item.getItemType().name();

            itemData.x = item.getX();
            itemData.y = item.getY();

            itemData.width = item.getWidth();
            itemData.height = item.getHeight();

            itemData.speed = item.getItemSpeed();
            itemData.vx = item.getVx();
            itemData.vy = item.getVy();

            itemData.duration = item.getDuration();
            itemData.collected = item.isCollected();

            data.items.add(itemData);
        }

        SaveManager.getInstance().saveGame(data);

        Gdx.app.log("Main", "Progress berhasil disimpan.");
    }

    private void restoreGame(GameSaveData data) {

        if (data == null) return;

        player.restorePlayer(
            data.playerHp,
            data.playerPower,
            data.playerScore,
            data.playerX,
            data.playerY,
            data.playerWeapon,
            data.specialIndex
        );

        enemies.clear();
        items.clear();
        specials.clear();

        for (GameSaveData.EnemySaveData enemyData : data.enemies) {

            Enemy enemy;

            if ("Fighter".equals(enemyData.type)) {

                enemy = ObjectFactory.createFighter(
                    enemyData.x,
                    enemyData.y,
                    enemyData.name,
                    enemyData.maxHp,
                    batch,
                    fighterTexture
                );

            } else if ("Betty".equals(enemyData.type)) {

                enemy = ObjectFactory.createBetty(
                    enemyData.x,
                    enemyData.y,
                    enemyData.name,
                    enemyData.maxHp,
                    batch,
                    bettyTexture
                );

            } else {
                continue;
            }

            enemy.restoreShootingState(
                enemyData.shootDelay,
                enemyData.shootInterval,
                enemyData.maxShots
            );

            enemy.restoreEnemy(
                enemyData.hp,
                enemyData.x,
                enemyData.y,
                enemyData.shootTimer,
                enemyData.shotsFired
            );

            enemies.add(enemy);
        }

        for (GameSaveData.ItemSaveData itemData : data.items) {

            ItemType type;

            try {
                type = ItemType.valueOf(itemData.type);
            } catch (Exception e) {
                continue;
            }

            Item item = new Item(
                itemData.x,
                itemData.y,
                itemData.width,
                itemData.height,
                itemData.speed,
                batch,
                null,
                type
            );

            item.restoreItem(
                itemData.x,
                itemData.y,
                itemData.speed,
                itemData.vx,
                itemData.vy,
                itemData.duration,
                itemData.collected
            );

            items.add(item);
        }

        Gdx.app.log("Main", "Progress berhasil dipulihkan.");
    }

    @Override
    public void dispose() {

        batch.dispose();
        font.dispose();

        menuTexture.dispose();
        pauseTexture.dispose();

        summonTextures.dispose();

        AssetManager.getInstance().dispose();
    }
}
