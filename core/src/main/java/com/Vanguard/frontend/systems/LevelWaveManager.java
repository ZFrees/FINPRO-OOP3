package com.Vanguard.frontend.systems;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.bosses.*;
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
import com.Vanguard.frontend.states.EnemyWaveState;
import com.Vanguard.frontend.states.WaveState;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;

import java.util.ArrayList;
import java.util.List;

public class LevelWaveManager {
    // HP musuh (skala Djito)
    public static final int FIGHTER_HP = 50;
    public static final int BETTY_HP = 500;
    public static final int BOUNCER_HP = 75;
    public static final int BUNKER_HP = Bunker.HP;   // 5x Fighter
    public static final int HOMER_HP = 200;

    private final List<GameObject> entities;
    private final BulletManager bulletManager;
    private final Player player;
    private final List<Enemy> enemies = new ArrayList<>();
    private WaveState currentState;

    public LevelWaveManager(List<GameObject> entities, BulletManager bulletManager, Player player) {
        this.entities = entities;
        this.bulletManager = bulletManager;
        this.player = player;
        setState(new EnemyWaveState());
    }

    public void setState(WaveState newState) {
        this.currentState = newState;
        if (currentState != null) {
            currentState.onEnter(this);
        }
    }

    public void update(float delta) {
        if (currentState != null) {
            currentState.update(this, delta);
        }
    }

    // ====================================================
    // Helper Spawn Methods
    // ====================================================

    public Enemy spawnEnemy(float x, float y, String name, int hp, String assetKey) {
        Enemy enemy = ObjectFactory.createEnemy(x, y, name, hp, assetKey);
        if (entities != null && !entities.contains(enemy)) {
            entities.add(enemy);
        }
        if (!enemies.contains(enemy)) {
            enemies.add(enemy);
        }
        return enemy;
    }

    public Enemy spawnEnemy(float x, float y, String name, int hp) {
        return spawnEnemy(x, y, name, hp, "air_force_1");
    }

    // ---- Musuh branch Djito: semuanya muncul dengan animasi summon ----

    private <T extends Enemy> T register(T enemy) {
        enemy.startSummon(ObjectFactory.createSummonAnimation());
        if (entities != null && !entities.contains(enemy)) {
            entities.add(enemy);
        }
        if (!enemies.contains(enemy)) {
            enemies.add(enemy);
        }
        return enemy;
    }

    /** Mendaftarkan musuh hasil Load Game: langsung aktif, tanpa animasi summon. */
    public <T extends Enemy> T addRestored(T enemy) {
        if (entities != null && !entities.contains(enemy)) {
            entities.add(enemy);
        }
        if (!enemies.contains(enemy)) {
            enemies.add(enemy);
        }
        return enemy;
    }

    public Fighter spawnFighter(float x, float y) {
        return register(ObjectFactory.createFighter(x, y, "Fighter", FIGHTER_HP));
    }

    public Interceptor spawnInterceptor(float x, float y) {
        return register(ObjectFactory.createInterceptor(x, y, "Interceptor", Interceptor.HP));
    }

    public Interceptor spawnInterceptorAtRandomTop() {
        return spawnInterceptor(
            MathUtils.random(40f, getScreenWidth() - 76f),
            getScreenHeight() - 60f);
    }


    public Gunship spawnGunship(float x, float y) {
        return register(ObjectFactory.createGunship(x, y, "Gunship", Gunship.HP));
    }

    public Gunship spawnGunshipAtRandomTop() {
        return spawnGunship(
            MathUtils.random(40f, getScreenWidth() - 100f),
            getScreenHeight() - 100f);
    }

    public Tank spawnTankAtRandomTop() {
        return register(ObjectFactory.createTank(
            MathUtils.random(40f, getScreenWidth() - 76f), getScreenHeight() - 50f, "Tank", Tank.HP));
    }

    public Cruiser spawnCruiser(float x, float y) {
        return register(ObjectFactory.createCruiser(x, y, "Cruiser", Cruiser.HP));
    }

    public Cruiser spawnCruiserAtRandomTop() {
        return spawnCruiser(
            MathUtils.random(40f, getScreenWidth() - 150f),
            getScreenHeight() - 80f);
    }

    public Homer spawnHomer(float x, float y) {
        return register(ObjectFactory.createHomer(x, y, "Homer", HOMER_HP));
    }

    /** Homer muncul di posisi acak dekat tepi atas, lalu melayang (hover) di area atas layar. */
    public Homer spawnHomerAtRandomTop() {
        return spawnHomer(MathUtils.random(40f, getScreenWidth() - 76f), getScreenHeight() - 120f);
    }

    public Bunker spawnBunker(float x, float y) {
        return register(ObjectFactory.createBunker(x, y, "Bunker", BUNKER_HP));
    }

    /** Bunker muncul di posisi acak pada bagian atas layar, lalu diam di sana. */
    public Bunker spawnBunkerAtRandomTop() {
        float x = MathUtils.random(40f, getScreenWidth() - 90f);
        float y = MathUtils.random(getScreenHeight() - 200f, getScreenHeight() - 90f);
        return spawnBunker(x, y);
    }

    public Betty spawnBetty(float x, float y) {
        return register(ObjectFactory.createBetty(x, y, "Betty", BETTY_HP));
    }

    public Bouncer spawnBouncer(float x, float y) {
        return register(ObjectFactory.createBouncer(x, y, "Bouncer", BOUNCER_HP));
    }

    /** Bouncer muncul di salah satu sudut atas layar (acak kiri/kanan). */
    public Bouncer spawnBouncerAtTopCorner() {
        float screenW = getScreenWidth();
        float screenH = getScreenHeight();
        float size = 36f;      // lebar/tinggi Bouncer
        float margin = 10f;    // jarak dari tepi layar
        float spread = 60f;    // seberapa jauh dari sudut persis

        boolean left = MathUtils.randomBoolean();
        float x = left
            ? margin + MathUtils.random(0f, spread)
            : screenW - size - margin - MathUtils.random(0f, spread);
        float y = screenH - size - margin - MathUtils.random(0f, spread);
        return spawnBouncer(x, y);
    }

    /** Fighter muncul di posisi acak dekat tepi atas. */
    public Fighter spawnFighterAtRandomTop() {
        return spawnFighter(MathUtils.random(40f, getScreenWidth() - 76f), getScreenHeight() - 120f);
    }

    public Overlord spawnOverlord() {
        float w = getScreenWidth();
        float h = getScreenHeight();
        return register(ObjectFactory.createOverlord((w - 96f) / 2f, h - 96f, player, w, h));
    }

    public Dreadnought spawnDreadnought() {
        float w = getScreenWidth();
        float h = getScreenHeight();
        return register(ObjectFactory.createDreadnought((w - 203f) / 2f, h - 96f, w, h));
    }

    public Aethelgard spawnAethelgard() {
        float w = getScreenWidth();
        float h = getScreenHeight();
        return register(ObjectFactory.createAethelgard((w - 120f) / 2f, h - 182f, player, w, h));
    }

    public SkyFortress spawnSkyFortress() {
        float w = getScreenWidth();
        float h = getScreenHeight();
        return register(ObjectFactory.createSkyFortress((w - 230f) / 2f, h - 200f - 20f, w, h));
    }

    public LostVanguard spawnLostVanguard() {
        float w = getScreenWidth();
        float h = getScreenHeight();
        return register(ObjectFactory.createLostVanguard(
            (w - 48f) / 2f, h - 68f, player, w, h,
            bulletManager::getActivePlayerBullets));
    }

    public float getScreenWidth() {
        return (Gdx.graphics != null && Gdx.graphics.getWidth() > 0) ? Gdx.graphics.getWidth() : 640f;
    }

    public float getScreenHeight() {
        return (Gdx.graphics != null && Gdx.graphics.getHeight() > 0) ? Gdx.graphics.getHeight() : 480f;
    }

    public Item spawnItem(float x, float y, ItemType type) {
        Item item = ObjectFactory.createItem(x, y, type);
        if (entities != null && !entities.contains(item)) {
            entities.add(item);
        }
        return item;
    }

    /**
     * Dipanggil tiap frame oleh state wave: membuang musuh yang sudah hancur / keluar layar dari daftar
     * wave, dan membuat musuh yang sudah selesai di-summon menembak.
     */
    public void updateActiveEnemies(float delta) {
        java.util.Iterator<Enemy> iter = enemies.iterator();
        while (iter.hasNext()) {
            Enemy enemy = iter.next();
            if (enemy == null || enemy.isDestroyed() || enemy.isOffScreen(getScreenWidth(), getScreenHeight())) {
                if (enemy != null && !enemy.isDestroyed()) {
                    enemy.destroy();
                }
                iter.remove();
                continue;
            }

            if (!enemy.isSummoning() && enemy.getShootingPattern() != null && enemy.canShoot(delta)) {
                enemy.shootBullet(bulletManager);
                AudioManager.getInstance().playSound(AudioManager.SFX_ENEMY_SHOOT);
            }
        }

        List<Object[]> summons = new ArrayList<>();
        for (Enemy e : enemies) {
            if (e instanceof SkyFortress f) summons.addAll(f.pollSummons());
        }
        for (Object[] s : summons) {
            float sx = (Float) s[0], sy = (Float) s[1];
            switch ((SkyFortress.SummonType) s[2]) {
                case INTERCEPTOR -> spawnInterceptor(sx, sy);
                default -> spawnFighter(sx, sy);
            }
        }
    }

    public boolean areAllEnemiesDefeated() {
        if (enemies.isEmpty()) return true;
        for (Enemy enemy : enemies) {
            // ItemBox muncul berkala dan hanyut di layar; bukan bagian dari wave, jadi tidak
            // boleh menahan wave berikutnya (tanpa ini stage tidak akan pernah selesai).
            if (enemy instanceof ItemBox) continue;
            if (enemy != null && !enemy.isDestroyed()) {
                return false;
            }
        }
        return true;
    }

    // ====================================================
    // Getters
    // ====================================================

    public List<GameObject> getEntities() { return entities; }
    public BulletManager getBulletManager() { return bulletManager; }
    public Player getPlayer() { return player; }
    public List<Enemy> getEnemies() { return enemies; }
    public WaveState getCurrentState() { return currentState; }
}
