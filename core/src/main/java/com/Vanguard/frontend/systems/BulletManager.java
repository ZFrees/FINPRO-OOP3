package com.Vanguard.frontend.systems;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.bullets.BulletType;
import com.Vanguard.frontend.objects.effects.BulletBurst;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.items.ItemType;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class BulletManager {
    // 1. Antrean Pool untuk Daur Ulang Objek (Object Pool Pattern)
    private final Queue<Bullet> playerBulletPool = new LinkedList<>();
    private final Queue<Bullet> enemyBulletPool = new LinkedList<>();

    // 2. Daftar Peluru Aktif di Layar
    private final List<Bullet> activePlayerBullets = new ArrayList<>();
    private final List<Bullet> activeEnemyBullets = new ArrayList<>();
    private List<GameObject> entities;

    // Efek ledakan kecil saat peluru mengenai sesuatu (dari branch Djito)
    private final List<BulletBurst> bursts = new ArrayList<>();

    // 3. Fallback untuk pemanggil lama (Main.java) yang memberikan SpriteBatch & Texture
    private final SpriteBatch defaultBatch;
    private final TextureRegion defaultPlayerRegion;
    private final TextureRegion defaultEnemyRegion;
    private final Map<String, TextureRegion> customRegions = new HashMap<>();

    public BulletManager() {
        this.defaultBatch = null;
        this.defaultPlayerRegion = null;
        this.defaultEnemyRegion = null;
    }

    public BulletManager(SpriteBatch batch, Texture defaultPlayerTexture, Texture defaultEnemyTexture) {
        this.defaultBatch = batch;
        this.defaultPlayerRegion = (defaultPlayerTexture != null) ? new TextureRegion(defaultPlayerTexture) : null;
        this.defaultEnemyRegion = (defaultEnemyTexture != null) ? new TextureRegion(defaultEnemyTexture) : null;
    }

    public void registerTexture(String key, Texture texture) {
        if (key != null && texture != null) {
            TextureRegion region = new TextureRegion(texture);
            customRegions.put(key, region);
            AssetManager.getInstance().registerRegion(key, region);
        }
    }

    public Bullet spawnPlayerBullet(float x, float y, float vx, float vy, int damage, String spriteKey) {
        return spawnPlayerBullet(x, y, vx, vy, damage, BulletType.VULCAN, spriteKey);
    }

    public Bullet spawnPlayerBullet(float x, float y, float vx, float vy, int damage) {
        return spawnPlayerBullet(x, y, vx, vy, damage, BulletType.VULCAN, "bullet_vulcan");
    }

    public Bullet spawnPlayerBullet(float x, float y, float vx, float vy, int damage, BulletType type) {
        return spawnPlayerBullet(x, y, vx, vy, damage, type, null);
    }

    public Bullet spawnPlayerBullet(float x, float y, float vx, float vy, int damage, BulletType type, String spriteKey) {
        BulletType resolvedType = (type != null) ? type : BulletType.VULCAN;
        String key = (spriteKey != null) ? spriteKey : "bullet_vulcan";
        TextureRegion region = resolveRegion(key, defaultPlayerRegion);

        Bullet bullet;
        if (!playerBulletPool.isEmpty()) {
            bullet = playerBulletPool.poll();
            bullet.init(x, y, vx, vy, resolvedType, damage, true);
        } else {
            bullet = ObjectFactory.createPlayerBullet(x, y, damage, resolvedType, key);
            bullet.init(x, y, vx, vy, resolvedType, damage, true);
        }
        if (region != null) {
            bullet.setSprite(region);
        }
        activePlayerBullets.add(bullet);
        return bullet;
    }

    public Bullet spawnEnemyBullet(float x, float y, float vx, float vy, int damage, String spriteKey) {
        return spawnEnemyBullet(x, y, vx, vy, damage, BulletType.BRATHA, spriteKey);
    }

    public Bullet spawnEnemyBullet(float x, float y, float vx, float vy, int damage) {
        return spawnEnemyBullet(x, y, vx, vy, damage, BulletType.BRATHA, "missile_bullet");
    }

    public Bullet spawnEnemyBullet(float x, float y, float vx, float vy, int damage, BulletType type) {
        return spawnEnemyBullet(x, y, vx, vy, damage, type, null);
    }

    public Bullet spawnEnemyBullet(float x, float y, float vx, float vy, int damage, BulletType type, String spriteKey) {
        BulletType resolvedType = (type != null) ? type : BulletType.BRATHA;
        String key = (spriteKey != null) ? spriteKey : "missile_bullet";
        TextureRegion region = resolveRegion(key, defaultEnemyRegion);

        Bullet bullet;
        if (!enemyBulletPool.isEmpty()) {
            bullet = enemyBulletPool.poll();
            bullet.init(x, y, vx, vy, resolvedType, damage, false);
        } else {
            bullet = ObjectFactory.createEnemyBullet(x, y, damage, resolvedType, key);
            bullet.init(x, y, vx, vy, resolvedType, damage, false);
        }
        if (region != null) {
            bullet.setSprite(region);
        }
        activeEnemyBullets.add(bullet);
        return bullet;
    }

    public Bullet spawnParriedBullet(float x, float y, float vx, float vy, int damage) {
        TextureRegion region = resolveRegion("enemy_bullet_1", defaultPlayerRegion);
        Bullet bullet;
        if (!playerBulletPool.isEmpty()) {
            bullet = playerBulletPool.poll();
            bullet.init(x, y, vx, vy, BulletType.LASER, damage, true);
        } else {
            bullet = ObjectFactory.createPlayerBullet(x, y, damage, BulletType.LASER, "enemy_bullet_1");
            bullet.init(x, y, vx, vy, BulletType.LASER, damage, true);
        }
        if (region != null) {
            bullet.setSprite(region);
        }
        activePlayerBullets.add(bullet);
        return bullet;
    }

    private TextureRegion resolveRegion(String key, TextureRegion fallback) {
        if (key != null) {
            TextureRegion fromCustom = customRegions.get(key);
            if (fromCustom != null) return fromCustom;
            TextureRegion fromAssets = AssetManager.getInstance().getTextureRegion(key);
            if (fromAssets != null) return fromAssets;
        }
        return fallback;
    }

    /** Menghancurkan peluru dan memunculkan efek ledakan kecil di posisinya. */
    public void explode(Bullet b) {
        if (b == null || b.isDestroyed()) return;
        bursts.add(new BulletBurst(
            b.getX() + b.getWidth() / 2f, b.getY() + b.getHeight() / 2f,   // (x, y) peluru = pojok kiri-bawah -> ambil titik tengah
            Math.max(b.getWidth(), b.getHeight())));
        b.destroy();
    }

    public void updateEffects(float delta) {
        for (int i = bursts.size() - 1; i >= 0; i--) {
            BulletBurst burst = bursts.get(i);
            burst.update(delta);
            if (burst.isFinished()) bursts.remove(i);
        }
    }

    /** Harus dipanggil di antara batch.begin() dan batch.end(). */
    public void renderEffects(SpriteBatch batch) {
        if (batch == null || bursts.isEmpty()) return;
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        for (BulletBurst burst : bursts) burst.render(batch);
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    public void clearEffects() {
        bursts.clear();
    }

    public void renderEffects() {
        renderEffects(this.defaultBatch);
    }

    public void update(float delta, float screenWidth, float screenHeight) {
        updateEffects(delta);
        Iterator<Bullet> playerIter = activePlayerBullets.iterator();
        while (playerIter.hasNext()) {
            Bullet obj = playerIter.next();
            obj.update(delta);
            if (obj.isOffScreen(screenWidth, screenHeight) || obj.isDestroyed()) {
                obj.destroy();
                playerIter.remove();
                playerBulletPool.offer(obj);
            }
        }

        Iterator<Bullet> enemyIter = activeEnemyBullets.iterator();
        while (enemyIter.hasNext()) {
            Bullet obj = enemyIter.next();
            obj.update(delta);
            if (obj.isOffScreen(screenWidth, screenHeight) || obj.isDestroyed()) {
                obj.destroy();
                enemyIter.remove();
                enemyBulletPool.offer(obj);
            }
        }
    }

    // Hapus seluruh peluru musuh aktif dan konversi menjadi item drop jika entities tersedia
    public void clearEnemyBullets(List<GameObject> entities) {
        Iterator<Bullet> iter = activeEnemyBullets.iterator();
        while (iter.hasNext()) {
            Bullet bullet = iter.next();
            if (entities != null) {
                Item newItem = ObjectFactory.createItem(bullet.getX(), bullet.getY(), ItemType.POWERUPS);
                entities.add(newItem);
            }
            bullet.destroy();
            iter.remove();
            enemyBulletPool.offer(bullet);
        }
    }

    public void recyclePlayerBullet(Bullet b) {
        if (b == null) return;
        b.destroy();
        playerBulletPool.offer(b);
    }

    public void recycleEnemyBullet(Bullet b) {
        if (b == null) return;
        b.destroy();
        enemyBulletPool.offer(b);
    }

    public void clearEnemyBullets() {
        clearEnemyBullets(null);
    }

    public void clearPlayerBullets() {
        Iterator<Bullet> iter = activePlayerBullets.iterator();
        while (iter.hasNext()) {
            Bullet bullet = iter.next();
            bullet.destroy();
            iter.remove();
            playerBulletPool.offer(bullet);
        }
    }

    public void render() {
        render(this.defaultBatch);
    }

    public void render(SpriteBatch batch) {
        if (batch == null) return;
        for (Bullet b : activePlayerBullets) {
            if (!b.isDestroyed()) b.render(batch);
        }
        for (Bullet b : activeEnemyBullets) {
            if (!b.isDestroyed()) b.render(batch);
        }
    }

    public List<Bullet> getActivePlayerBullets() { return activePlayerBullets; }
    public List<Bullet> getActiveEnemyBullets() { return activeEnemyBullets; }
    public List<Bullet> getPlayerActive() { return activePlayerBullets; }
    public List<Bullet> getEnemyActive() { return activeEnemyBullets; }
    public int getPlayerPoolSize() { return playerBulletPool.size(); }
    public int getEnemyPoolSize() { return enemyBulletPool.size(); }
    public int playerPoolSize() { return playerBulletPool.size(); }
    public int enemyPoolSize() { return enemyBulletPool.size(); }
    public List<GameObject> getEntities() { return entities; }
    public void setEntities(List<GameObject> entities) { this.entities = entities; }
}
