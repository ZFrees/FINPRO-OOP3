package com.Vanguard.frontend.systems;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.bosses.*;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.enemies.Betty;
import com.Vanguard.frontend.objects.enemies.Bouncer;
import com.Vanguard.frontend.objects.enemies.Bunker;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.Vanguard.frontend.objects.enemies.Fighter;
import com.Vanguard.frontend.objects.enemies.Cruiser;
import com.Vanguard.frontend.objects.enemies.Gunship;
import com.Vanguard.frontend.objects.enemies.Homer;
import com.Vanguard.frontend.objects.enemies.Interceptor;
import com.Vanguard.frontend.objects.enemies.Tank;
import com.Vanguard.frontend.objects.enemies.ItemBox;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.specials.SlowMotion;
import com.Vanguard.frontend.objects.specials.SpecialAttack;
import com.Vanguard.frontend.observers.GameObserver;
import com.Vanguard.frontend.states.BossWaveState;
import com.Vanguard.frontend.states.EnemyWaveState;
import com.Vanguard.frontend.states.WaveState;
import com.Vanguard.frontend.states.ShopState;
import com.Vanguard.frontend.states.StageClearState;
import com.Vanguard.frontend.objects.specials.SpecialUpgrade;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class StageFacade {
    private static final float PLAYFIELD_WIDTH = 640f;
    private static final float PLAYFIELD_HEIGHT = 480f;
    private static final int PLAYER_HP = Player.MAX_PLAYER_HP;

    private final List<GameObject> entities = new ArrayList<>();
    private final List<SpecialAttack> specials = new ArrayList<>();

    private final BulletManager bulletManager = new BulletManager();
    private final CollisionReferee collisionReferee = new CollisionReferee();
    private final Player player;
    private LevelWaveManager waveManager;
    private TextureRegion backgroundRegion;   // latar stage (lihat drawBackground)
    private String displayedMapKey = null;    // peta yang sedang digambar (null = belum ada; langsung tampil terang)
    private float backgroundFade = 1f;        // 0 = hitam, 1 = terang penuh (lihat updateBackgroundFade)
    private int lastStageNumber = 1;          // dipakai saat state tidak membawa nomor stage (StageClear)
    private float backgroundScroll = 0f;      // piksel layar yang sudah tergulir
    private static final float BACKGROUND_SCROLL_SPEED = 40f;   // piksel layar per detik (Tank.GROUND_SPEED harus sama)
    // Pergantian latar antar stage: gambar lama menggelap sampai hitam, lalu gambar baru muncul dari hitam.
    // Fade-out sengaja lebih pendek dari jeda sesudah boss kalah (BossWaveState.OUTRO_DELAY = 3 dtk) supaya
    // layar sudah hitam tepat saat stage berikutnya dimulai.
    private static final float BACKGROUND_FADE_OUT_TIME = 2.5f;
    private static final float BACKGROUND_FADE_IN_TIME = 2.0f;

    private float boxSpawnTimer = 5.5f;
    private float randomItemTimer = 9.0f;

    public StageFacade() {
        this(null);
    }

    public StageFacade(GameObserver observer) {
        this.player = ObjectFactory.createPlayer(280f, 50f, "Vanguard", PLAYER_HP, 1, 3);
        if (observer != null) {
            player.registerObserver(observer);
        }
        entities.add(player);
        bulletManager.setEntities(entities);
        this.waveManager = new LevelWaveManager(entities, bulletManager, player);
    }

    public void update(float delta) {
        updateBackgroundFade(delta);
        if (isShopping()) {   // sesi belanja: dunia dibekukan sampai player memilih
            updateShop(delta);
            return;
        }
        shopPrepared = false;
        float width = getPlayfieldWidth();
        float height = getPlayfieldHeight();

        float worldTimeScale = getWorldTimeScale();
        float worldDelta = delta * worldTimeScale;

        // Saat Stop Time (SlowMo Lv.3), latar berhenti menggulir untuk menegaskan waktu berhenti
        backgroundScroll += BACKGROUND_SCROLL_SPEED * worldDelta;

        if (!isStageClear() && !isGameOver()) {
            player.input();
            player.shootBullet(bulletManager);

            SpecialAttack firedSpecial = player.shootSpecial();
            if (firedSpecial != null) {
                specials.add(firedSpecial);
            }

            // Hanya aktifkan ability baru jika tidak ada ability lain yang sedang aktif
            player.tryActivateNextPowerUp(width, height);
        }

        if (worldDelta > 0f) {
            updatePeriodicSpawns(worldDelta, width, height);
            waveManager.update(worldDelta);
        }

        player.updateActiveWingman(delta, entities);
        updateSpecials(delta);
        updateEntitiesWithTimeScale(delta, worldDelta, width, height);
        bulletManager.updateEffects(delta);
        updateBulletsWithTimeScale(delta, worldDelta, width, height);
        collisionReferee.resolveCollisions(player, entities, bulletManager);
    }

    private void updatePeriodicSpawns(float worldDelta, float width, float height) {
        if (isStageClear() || isGameOver()) return;

        boxSpawnTimer -= worldDelta;
        if (boxSpawnTimer <= 0f) {
            boxSpawnTimer = MathUtils.random(7f, 11f);
            float spawnX = MathUtils.random(40f, Math.max(80f, width - 68f));
            spawnItemBox(spawnX, height + 10f, MathUtils.randomBoolean());
        }

        randomItemTimer -= worldDelta;
        if (randomItemTimer <= 0f) {
            randomItemTimer = MathUtils.random(9f, 14f);
            float spawnX = MathUtils.random(40f, Math.max(80f, width - 60f));
            int roll = MathUtils.random(2);
            ItemType randomType = switch (roll) {
                case 0 -> ItemType.POWERUP;
                case 1 -> ItemType.FAIRY;
                default -> ItemType.BOOST;
            };
            spawnItem(spawnX, height + 10f, randomType);
        }
    }

    public float getWorldTimeScale() {
        SlowMotion slowMo = player.getActiveSlowMotion();
        return (slowMo != null) ? slowMo.getWorldTimeScale() : 1.0f;
    }

    public boolean isSlowMotionActive() {
        return player.isSlowMotionActive();
    }

    private void updateEntitiesWithTimeScale(float playerDelta, float worldDelta, float width, float height) {
        Iterator<GameObject> iterator = entities.iterator();
        while (iterator.hasNext()) {
            GameObject entity = iterator.next();
            float dt = (entity instanceof Player) ? playerDelta : worldDelta;
            if (dt > 0f) {
                entity.update(dt);
            }

            if (entity != player && (entity.isOffScreen(width, height) || entity.isDestroyed())) {
                iterator.remove();
            }
        }
    }

    private void updateBulletsWithTimeScale(float playerDelta, float worldDelta, float width, float height) {
        Iterator<Bullet> pIter = bulletManager.getActivePlayerBullets().iterator();
        while (pIter.hasNext()) {
            Bullet b = pIter.next();
            b.update(playerDelta);
            if (b.isOffScreen(width, height) || b.isDestroyed()) {
                pIter.remove();
                bulletManager.recyclePlayerBullet(b);
            }
        }

        Iterator<Bullet> eIter = bulletManager.getActiveEnemyBullets().iterator();
        while (eIter.hasNext()) {
            Bullet b = eIter.next();
            if (worldDelta > 0f) {
                b.update(worldDelta);
            }
            if (b.isOffScreen(width, height) || b.isDestroyed()) {
                eIter.remove();
                bulletManager.recycleEnemyBullet(b);
            }
        }
    }

    private void updateSpecials(float delta) {
        Iterator<SpecialAttack> iter = specials.iterator();
        while (iter.hasNext()) {
            SpecialAttack special = iter.next();
            special.update(delta);
            special.checkHits(entities, player);

            if (special.isFinished()) {
                iter.remove();
            }
        }
    }

    public Item spawnItem(float x, float y, ItemType type) {
        return waveManager.spawnItem(x, y, type);
    }

    public ItemBox spawnItemBox(float x, float y, boolean isMissileBoxM) {
        ItemBox box = ObjectFactory.createItemBox(x, y, isMissileBoxM);
        entities.add(box);
        waveManager.getEnemies().add(box);
        return box;
    }

    // ====================================================
    // Sesi belanja
    // ====================================================

    private boolean shopPrepared = false;

    public boolean isShopping() {
        return waveManager.getCurrentState() instanceof ShopState;
    }

    /** True saat latar sudah gelap dan menu belanja boleh dipilih. */
    public boolean isShopOpen() {
        return isShopping() && backgroundFade <= 0.02f;
    }

    private void updateShop(float delta) {
        if (!shopPrepared) {
            shopPrepared = true;
            // Hapus sisa musuh (ItemBox, dll.), peluru, dan special yang masih terbang.
            for (GameObject entity : entities) {
                if (entity instanceof Enemy enemy) enemy.destroy();
            }
            entities.removeIf(e -> e instanceof Enemy);
            waveManager.getEnemies().clear();
            specials.clear();
            bulletManager.clearPlayerBullets();
        }
        bulletManager.clearEnemyBullets();
        bulletManager.updateEffects(delta);
    }

    /** Dipanggil menu belanja setelah player memilih; latar kembali terang saat stage berikutnya mulai. */
    public void completeShop(SpecialUpgrade choice) {
        if (waveManager.getCurrentState() instanceof ShopState shop) {
            shop.choose(waveManager, choice);
        }
    }

    public boolean isStageClear() {
        return waveManager.getCurrentState() instanceof StageClearState;
    }

    public void restart() {
        entities.clear();
        specials.clear();
        bulletManager.clearEnemyBullets();
        bulletManager.clearPlayerBullets();
        bulletManager.clearEffects();

        entities.add(player);
        player.resetGame();
        waveManager = new LevelWaveManager(entities, bulletManager, player);
    }

    // ====================================================
    // Save / Load
    // ====================================================

    public GameSaveData createSaveData() {
        GameSaveData data = new GameSaveData();
        data.player = player.captureState();
        data.boxSpawnTimer = boxSpawnTimer;
        data.randomItemTimer = randomItemTimer;
        SlowMotion slowMo = player.getActiveSlowMotion();
        data.slowMoElapsed = (slowMo != null) ? slowMo.getElapsed() : 0f;

        if (waveManager.getCurrentState() instanceof EnemyWaveState waveState) {
            data.waveState = "ENEMY";
            data.stage = waveState.getStage();
            data.currentWave = waveState.getCurrentWave();
            data.spawnedInWave = waveState.getSpawnedInWave();
            data.waveSpawnTimer = waveState.getSpawnTimer();
        } else if (waveManager.getCurrentState() instanceof ShopState shopState) {
            data.waveState = "SHOP";
            data.stage = shopState.getNextStage();   // stage yang akan dimulai setelah belanja
        } else {
            data.waveState = "BOSS";
            if (waveManager.getCurrentState() instanceof BossWaveState bossState) {
                data.stage = bossState.getStage();
            }
        }

        for (GameObject entity : entities) {
            if (entity == player || entity.isDestroyed()) continue;

            if (entity instanceof Enemy enemy) {
                GameSaveData.EnemySaveData e = new GameSaveData.EnemySaveData();
                if (enemy instanceof Overlord) e.type = "Overlord";
                else if (enemy instanceof Aethelgard) e.type = "Aethelgard";
                else if (enemy instanceof Dreadnought) e.type = "Dreadnought";
                else if (enemy instanceof SkyFortress) e.type = "SkyFortress";
                else if (enemy instanceof LostVanguard) e.type = "LostVanguard";
                else if (enemy instanceof Fighter) e.type = "Fighter";
                else if (enemy instanceof Betty) e.type = "Betty";
                else if (enemy instanceof Bouncer) e.type = "Bouncer";
                else if (enemy instanceof Bunker) e.type = "Bunker";
                else if (enemy instanceof Homer) e.type = "Homer";
                else if (enemy instanceof Interceptor) e.type = "Interceptor";
                else if (enemy instanceof Gunship) e.type = "Gunship";
                else if (enemy instanceof Tank) e.type = "Tank";
                else if (enemy instanceof Cruiser) e.type = "Cruiser";
                else if (enemy instanceof ItemBox box) {
                    e.type = "ItemBox";
                    e.missileBoxM = box.isMissileBoxM();
                    e.itemDrop = box.getItemDrop() != null ? box.getItemDrop().name() : null;
                } else continue;

                e.name = enemy.getName();
                e.x = enemy.getX();
                e.y = enemy.getY();
                e.hp = enemy.getHp();
                e.maxHp = enemy.getMaxHp();
                e.shootTimer = enemy.getShootTimer();
                e.shotsFired = enemy.getShotsFired();
                e.burstCount = enemy.getBurstCount();
                data.enemies.add(e);
            } else if (entity instanceof Item item) {
                GameSaveData.ItemSaveData i = new GameSaveData.ItemSaveData();
                i.type = item.getItemType().name();
                i.x = item.getX();
                i.y = item.getY();
                i.duration = item.getDuration();
                data.items.add(i);
            }
        }
        return data;
    }

    public void restoreFromSaveData(GameSaveData data) {
        if (data == null) return;

        entities.clear();
        specials.clear();
        bulletManager.clearEnemyBullets();
        bulletManager.clearPlayerBullets();
        bulletManager.clearEffects();

        entities.add(player);
        player.restoreState(data.player);

        boxSpawnTimer = data.boxSpawnTimer;
        randomItemTimer = data.randomItemTimer;

        waveManager = new LevelWaveManager(entities, bulletManager, player);
        displayedMapKey = null;   // latar langsung tampil sesuai stage yang dimuat (tanpa fade)

        Boss restoredBoss = null;
        for (GameSaveData.EnemySaveData e : data.enemies) {
            Enemy enemy = createEnemyFromSave(e);
            if (enemy == null) continue;
            enemy.restoreCombatState(e.hp, e.shootTimer, e.shotsFired, e.burstCount);
            waveManager.addRestored(enemy);
            if (enemy instanceof Boss boss) restoredBoss = boss;
        }

        for (GameSaveData.ItemSaveData i : data.items) {
            try {
                ItemType type = ItemType.valueOf(i.type);
                Item item = waveManager.spawnItem(i.x, i.y, type);
                item.restoreState(i.x, i.y, i.duration);
            } catch (IllegalArgumentException ignored) {
            }
        }

        if ("SHOP".equals(data.waveState)) {
            lastStageNumber = Math.max(1, data.stage - 1);
            waveManager.setState(new ShopState(Math.max(2, data.stage)));
        } else if ("BOSS".equals(data.waveState) && restoredBoss != null) {
            waveManager.setState(new BossWaveState(Math.max(1, data.stage), restoredBoss));
        } else if ("BOSS".equals(data.waveState)) {
            waveManager.setState(new BossWaveState(Math.max(1, data.stage)));   // boss tidak ada di save -> spawn baru
        } else {
            EnemyWaveState waveState = EnemyWaveState.forStage(data.stage);
            waveManager.setState(waveState);
            waveState.restoreProgress(data.currentWave, data.spawnedInWave, data.waveSpawnTimer);
        }
    }

    private Enemy createEnemyFromSave(GameSaveData.EnemySaveData e) {
        if (e == null || e.type == null) return null;
        int maxHp = Math.max(1, e.maxHp);
        String name = e.name != null ? e.name : e.type;
        Enemy enemy;
        switch (e.type) {
            case "Fighter" -> enemy = ObjectFactory.createFighter(e.x, e.y, name, maxHp);
            case "Betty" -> enemy = ObjectFactory.createBetty(e.x, e.y, name, maxHp);
            case "Bouncer" -> enemy = ObjectFactory.createBouncer(e.x, e.y, name, maxHp);
            case "Bunker" -> enemy = ObjectFactory.createBunker(e.x, e.y, name, maxHp);
            case "Homer" -> enemy = ObjectFactory.createHomer(e.x, e.y, name, maxHp);
            case "Interceptor" -> enemy = ObjectFactory.createInterceptor(e.x, e.y, name, maxHp);
            case "Gunship" -> enemy = ObjectFactory.createGunship(e.x, e.y, name, maxHp);
            case "Tank" -> enemy = ObjectFactory.createTank(e.x, e.y, name, maxHp);
            case "Cruiser" -> enemy = ObjectFactory.createCruiser(e.x, e.y, name, maxHp);
            case "Dreadnought" -> enemy = ObjectFactory.createDreadnought(e.x, e.y, getPlayfieldWidth(), getPlayfieldHeight());
            case "Aethelgard" -> enemy = ObjectFactory.createAethelgard(e.x, e.y, player, getPlayfieldWidth(), getPlayfieldHeight());
            case "Overlord" -> enemy = ObjectFactory.createOverlord(e.x, e.y, player, getPlayfieldWidth(), getPlayfieldHeight());
            case "SkyFortress" -> enemy = ObjectFactory.createSkyFortress(e.x, e.y, getPlayfieldWidth(), getPlayfieldHeight());
            case "LostVanguard" -> enemy = ObjectFactory.createLostVanguard(
                e.x, e.y, player, getPlayfieldWidth(), getPlayfieldHeight(),
                bulletManager::getActivePlayerBullets);
            case "ItemBox" -> {
                ItemBox box = ObjectFactory.createItemBox(e.x, e.y, e.missileBoxM);
                if (e.itemDrop != null) {
                    try {
                        box.setItemDrop(ItemType.valueOf(e.itemDrop));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                enemy = box;
            }
            default -> {
                return null;
            }
        }
        enemy.setX(e.x);
        enemy.setY(e.y);
        return enemy;
    }

    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        if (batch == null) return;

        // 1. Render background entities (Musuh, ItemBox, Item)
        batch.begin();
        drawBackground(batch);
        for (GameObject entity : entities) {
            if (entity != player && !entity.isDestroyed()) {
                entity.render(batch);
            }
        }
        batch.end();

        // 2. Filter abu-abu muda (lebih dingin/kebiruan saat Stop Time Lv.3)
        if (isSlowMotionActive() && shapeRenderer != null) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            SlowMotion slowMo = player.getActiveSlowMotion();
            if (slowMo != null && slowMo.isStopTime()) {
                shapeRenderer.setColor(0.65f, 0.75f, 0.90f, 0.36f);
            } else {
                shapeRenderer.setColor(0.78f, 0.78f, 0.82f, 0.32f);
            }
            shapeRenderer.rect(0, 0, getPlayfieldWidth(), getPlayfieldHeight());
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        // 3. Render Player, Player Bullets (termasuk Plasma kotak ungu tua), Peluru musuh, Special, dan Wingman Support
        batch.begin();
        if (!player.isDestroyed()) {
            player.render(batch);
        }
        for (Bullet playerBullet : bulletManager.getActivePlayerBullets()) {
            if (!playerBullet.isDestroyed()) {
                playerBullet.render(batch);
            }
        }
        for (Bullet enemyBullet : bulletManager.getActiveEnemyBullets()) {
            if (!enemyBullet.isDestroyed()) {
                enemyBullet.render(batch);
            }
        }
        for (SpecialAttack special : specials) {
            special.render(batch);
        }
        player.renderActiveWingman(batch);
        bulletManager.renderEffects(batch);
        batch.end();

        // 4. Focus Hitbox indicator
        renderOverlay(shapeRenderer);
    }

    public void render(SpriteBatch batch) {
        render(batch, null);
    }

    /** Nomor stage saat ini (1..3): stage = rangkaian wave musuh yang diakhiri satu boss. */
    private int currentStageNumber() {
        WaveState state = waveManager.getCurrentState();
        if (state instanceof EnemyWaveState ws) {
            lastStageNumber = ws.getStage();
        } else if (state instanceof BossWaveState b) {
            lastStageNumber = b.getStage();
        }
        return lastStageNumber;   // StageClear: tetap peta stage terakhir
    }

    /** Satu latar per stage: GameMap (stage 1), GameMap2 (stage 2), GameMap3 (stage 3). */
    private static String mapKeyForStage(int stage) {
        return switch (stage) {
            case 2 -> "map_2";
            case 3 -> "map_3";
            case 4 -> "map_2";   // belum ada gambar khusus: pakai ulang GameMap2
            case 5 -> "map_3";   // belum ada gambar khusus: pakai ulang GameMap3
            default -> "map_main";
        };
    }

    /**
     * Mengatur kecerahan latar. Saat stage berganti, gambar lama menggelap perlahan sampai hitam; baru
     * setelah hitam gambar diganti dan gambar stage berikutnya muncul dari hitam sampai terang penuh.
     * Penggelapan sudah dimulai begitu boss kalah (sebelum stage berikutnya dimulai). Memakai delta
     * asli (tidak terpengaruh Slow Motion).
     */
    private void updateBackgroundFade(float delta) {
        String wanted = mapKeyForStage(currentStageNumber());

        if (displayedMapKey == null) {          // pertama kali / setelah load: langsung tampil
            displayedMapKey = wanted;
            backgroundRegion = null;
            backgroundFade = 1f;
            return;
        }

        boolean changing = !wanted.equals(displayedMapKey);
        boolean leaving = isShopping()   // latar tetap gelap selama belanja
            || (waveManager.getCurrentState() instanceof BossWaveState b && b.isLeavingStage());

        if (changing || leaving) {
            backgroundFade = Math.max(0f, backgroundFade - delta / BACKGROUND_FADE_OUT_TIME);
            if (changing && backgroundFade <= 0f) {   // sudah hitam: ganti gambar
                displayedMapKey = wanted;
                backgroundRegion = null;
                backgroundScroll = 0f;
            }
        } else {
            backgroundFade = Math.min(1f, backgroundFade + delta / BACKGROUND_FADE_IN_TIME);
        }
    }

    /**
     * Menggambar peta latar yang bergulir ke bawah. Peta berupa gambar sangat tinggi (mis. 391x3822),
     * jadi lebarnya diskalakan memenuhi layar dan hanya bagian setinggi layar yang digambar; berkas
     * aslinya tidak diubah ukurannya. Peta mulai dari bagian bawah gambar lalu naik, dan mengulang dari
     * awal bila sudah sampai ujung. Gulir diulang dari awal saat peta berganti (pergantian stage).
     */
    private void drawBackground(SpriteBatch batch) {
        if (displayedMapKey == null) {
            displayedMapKey = mapKeyForStage(currentStageNumber());
            backgroundFade = 1f;
        }
        if (backgroundRegion == null) {
            TextureRegion source = AssetManager.getInstance().getTextureRegion(displayedMapKey);
            if (source == null) return;
            backgroundRegion = new TextureRegion(source);
            backgroundRegion.getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        float screenW = getPlayfieldWidth();
        float screenH = getPlayfieldHeight();
        int texW = backgroundRegion.getTexture().getWidth();
        int texH = backgroundRegion.getTexture().getHeight();

        float scale = screenW / texW;
        float visibleSrcH = Math.min(texH, screenH / scale);
        float travel = Math.max(1f, texH - visibleSrcH);
        float scrolled = (backgroundScroll / scale) % travel;
        int srcTop = Math.round(travel - scrolled);

        backgroundRegion.setRegion(0, srcTop, texW, Math.round(visibleSrcH));

        // Kecerahan dihaluskan (smoothstep) agar gelap -> hitam -> terang terasa mulus, bukan linear.
        float f = backgroundFade;
        float brightness = f * f * (3f - 2f * f);
        batch.setColor(brightness, brightness, brightness, 1f);
        batch.draw(backgroundRegion, 0f, 0f, screenW, screenH);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    public void renderOverlay(ShapeRenderer shapeRenderer) {
        player.renderFocusIndicator(shapeRenderer);
    }

    private float getPlayfieldWidth() {
        return (Gdx.graphics != null && Gdx.graphics.getWidth() > 0) ? Gdx.graphics.getWidth() : PLAYFIELD_WIDTH;
    }

    private float getPlayfieldHeight() {
        return (Gdx.graphics != null && Gdx.graphics.getHeight() > 0) ? Gdx.graphics.getHeight() : PLAYFIELD_HEIGHT;
    }

    public boolean isGameOver() { return player.isGameOver(); }
    public long getScore() { return player.getScore(); }
    public Player getPlayer() { return player; }
    public BulletManager getBulletManager() { return bulletManager; }
    public LevelWaveManager getWaveManager() { return waveManager; }
}
