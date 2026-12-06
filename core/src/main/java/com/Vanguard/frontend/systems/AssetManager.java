package com.Vanguard.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssetManager {
    private static AssetManager instance;

    // 2. Cache untuk Flyweight Pattern
    private final Map<String, TextureRegion> textureRegionMap;
    private final Map<String, Animation<TextureRegion>> animationMap;
    private final Map<String, Texture> textureMap;

    private static final Comparator<String> NATURAL_FILENAME_COMPARATOR = (pathA, pathB) -> {
        String nameA = extractFileName(pathA);
        String nameB = extractFileName(pathB);
        int i = 0;
        int j = 0;
        while (i < nameA.length() && j < nameB.length()) {
            char ca = nameA.charAt(i);
            char cb = nameB.charAt(j);
            if (Character.isDigit(ca) && Character.isDigit(cb)) {
                int startA = i;
                while (i < nameA.length() && Character.isDigit(nameA.charAt(i))) i++;
                int startB = j;
                while (j < nameB.length() && Character.isDigit(nameB.charAt(j))) j++;

                String numA = nameA.substring(startA, i).replaceFirst("^0+(?!$)", "");
                String numB = nameB.substring(startB, j).replaceFirst("^0+(?!$)", "");
                if (numA.length() != numB.length()) {
                    return Integer.compare(numA.length(), numB.length());
                }
                int cmp = numA.compareTo(numB);
                if (cmp != 0) return cmp;
            } else {
                int cmp = Character.compare(Character.toLowerCase(ca), Character.toLowerCase(cb));
                if (cmp != 0) return cmp;
                i++;
                j++;
            }
        }
        return Integer.compare(nameA.length(), nameB.length());
    };

    private AssetManager() {
        textureRegionMap = new HashMap<>();
        animationMap = new HashMap<>();
        textureMap = new HashMap<>();
    }

    public static AssetManager getInstance() {
        if (instance == null) {
            instance = new AssetManager();
        }
        return instance;
    }

    public Texture loadTexture(String filename) {
        if (filename == null || filename.isBlank()) {
            return null;
        }
        if (textureMap.containsKey(filename)) {
            return textureMap.get(filename);
        }

        if (Gdx.files != null && Gdx.files.internal(filename).exists()) {
            Texture newTexture = new Texture(Gdx.files.internal(filename));
            textureMap.put(filename, newTexture);
            return newTexture;
        }

        return null;
    }

    // ========================================================================
// Register the Region Textures
// ========================================================================

    public TextureRegion registerStaticTexture(String filename) {
        return registerStaticTexture(filename, filename);
    }

    public TextureRegion registerStaticTexture(String key, String filename) {
        Texture tex = loadTexture(filename);
        if (tex == null) {
            return null;
        }
        TextureRegion region = new TextureRegion(tex);
        textureRegionMap.put(key, region);
        return region;
    }

    // Mendaftarkan region tunggal
    public void registerRegion(String key, TextureRegion region) {
        if (key != null && region != null) {
            textureRegionMap.put(key, region);
        }
    }

    public void registerRegionFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int col) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            if (row >= 0 && row < grid.length && col >= 0 && col < grid[row].length) {
                textureRegionMap.put(key, grid[row][col]);
            }
        }
    }

    // ========================================================================
    // Fitur 2: Baca semua frame dalam 1 file PNG (1 baris atau multi-baris)
    // ========================================================================

    public void registerAnimationFromFullSheet(String key, String filename, int tileWidth, int tileHeight, float frameDuration) {
        registerAnimationFromFullSheet(key, filename, tileWidth, tileHeight, frameDuration, Animation.PlayMode.LOOP);
    }

    public void registerAnimationFromFullSheet(String key, String filename, int tileWidth, int tileHeight, float frameDuration, Animation.PlayMode playMode) {
        registerAnimationFromFullSheet(key, filename, tileWidth, tileHeight, 0, -1, frameDuration, playMode);
    }

    /**
     * Membaca seluruh frame dari sprite sheet 1 baris maupun multi-baris (row-major).
     * Parameter frameCount &lt;= 0 berarti mengambil seluruh sel mulai dari startFrameIndex sampai akhir sheet.
     */
    public void registerAnimationFromFullSheet(String key, String filename, int tileWidth, int tileHeight,
                                               int startFrameIndex, int frameCount, float frameDuration, Animation.PlayMode playMode) {
        Texture tex = loadTexture(filename);
        if (tex == null || tileWidth <= 0 || tileHeight <= 0) {
            return;
        }

        TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
        List<TextureRegion> allFrames = new ArrayList<>();
        for (TextureRegion[] rowRegions : grid) {
            allFrames.addAll(Arrays.asList(rowRegions));
        }

        if (allFrames.isEmpty() || startFrameIndex < 0 || startFrameIndex >= allFrames.size()) {
            return;
        }

        int available = allFrames.size() - startFrameIndex;
        int count = (frameCount <= 0) ? available : Math.min(frameCount, available);
        if (count <= 0) {
            return;
        }

        TextureRegion[] frames = new TextureRegion[count];
        for (int i = 0; i < count; i++) {
            frames[i] = allFrames.get(startFrameIndex + i);
        }

        storeAnimation(key, frames, frameDuration, playMode);
    }

    // Overload praktis: mendaftarkan animasi dari baris tertentu mulai kolom 0 dengan PlayMode.LOOP
    public void registerAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int numFrames, float frameDuration) {
        registerAnimationFromSheet(key, filename, tileWidth, tileHeight, row, 0, numFrames, frameDuration, Animation.PlayMode.LOOP);
    }

    public void registerAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int startCol, int numFrames, float frameDuration, Animation.PlayMode playMode) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            if (row < 0 || row >= grid.length || startCol < 0 || startCol + numFrames > grid[row].length) {
                return;
            }
            TextureRegion[] frames = new TextureRegion[numFrames];
            for (int i = 0; i < numFrames; i++) {
                frames[i] = grid[row][startCol + i];
            }
            storeAnimation(key, frames, frameDuration, playMode);
        }
    }

    public void registerFlippedAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int numFrames, float frameDuration, boolean flipX, boolean flipY) {
        registerFlippedAnimationFromSheet(key, filename, tileWidth, tileHeight, row, 0, numFrames, frameDuration, Animation.PlayMode.LOOP, flipX, flipY);
    }

    public void registerFlippedAnimationFromSheet(String key, String filename, int tileWidth, int tileHeight, int row, int startCol, int numFrames, float frameDuration, Animation.PlayMode playMode, boolean flipX, boolean flipY) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            TextureRegion[][] grid = TextureRegion.split(tex, tileWidth, tileHeight);
            if (row < 0 || row >= grid.length || startCol < 0 || startCol + numFrames > grid[row].length) {
                return;
            }
            TextureRegion[] frames = new TextureRegion[numFrames];
            for (int i = 0; i < numFrames; i++) {
                TextureRegion frame = new TextureRegion(grid[row][startCol + i]);
                frame.flip(flipX, flipY);
                frames[i] = frame;
            }
            storeAnimation(key, frames, frameDuration, playMode);
        }
    }

    // ========================================================================
    // Fitur 3: Baca semua file .png dalam 1 folder (terurut) menjadi 1 Animation
    // ========================================================================

    public void registerAnimationFromFolder(String key, String folderPath, float frameDuration) {
        registerAnimationFromFolder(key, folderPath, frameDuration, Animation.PlayMode.LOOP);
    }

    public void registerAnimationFromFolder(String key, String folderPath, float frameDuration, Animation.PlayMode playMode) {
        if (Gdx.files == null || folderPath == null || folderPath.isBlank()) {
            return;
        }

        String normalizedFolder = folderPath.replace('\\', '/');
        while (normalizedFolder.endsWith("/")) {
            normalizedFolder = normalizedFolder.substring(0, normalizedFolder.length() - 1);
        }

        List<String> pngPaths = listPngFilesInFolder(normalizedFolder);
        if (pngPaths.isEmpty()) {
            if (Gdx.app != null) {
                Gdx.app.error("AssetManager", "Tidak ditemukan file .png di folder: " + normalizedFolder);
            }
            return;
        }

        pngPaths.sort(NATURAL_FILENAME_COMPARATOR);

        List<TextureRegion> loadedFrames = new ArrayList<>(pngPaths.size());
        for (String path : pngPaths) {
            Texture tex = loadTexture(path);
            if (tex != null) {
                loadedFrames.add(new TextureRegion(tex));
            }
        }

        if (!loadedFrames.isEmpty()) {
            storeAnimation(key, loadedFrames.toArray(new TextureRegion[0]), frameDuration, playMode);
        }
    }

    private List<String> listPngFilesInFolder(String normalizedFolder) {
        List<String> result = new ArrayList<>();
        FileHandle dirHandle = Gdx.files.internal(normalizedFolder);
        if (dirHandle.exists() && dirHandle.isDirectory()) {
            for (FileHandle child : dirHandle.list(".png")) {
                if (!child.isDirectory()) {
                    result.add(normalizedFolder + "/" + child.name());
                }
            }
        }

        // Fallback untuk distribusi JAR/classpath di mana FileHandle.list() bisa kosong
        if (result.isEmpty()) {
            FileHandle assetsList = Gdx.files.internal("assets.txt");
            if (assetsList.exists()) {
                String prefix = normalizedFolder + "/";
                String[] lines = assetsList.readString("UTF-8").split("\\r?\\n");
                for (String rawLine : lines) {
                    String line = rawLine.trim().replace('\\', '/');
                    if (line.startsWith(prefix) && line.toLowerCase().endsWith(".png")) {
                        String remainder = line.substring(prefix.length());
                        if (!remainder.contains("/")) {
                            result.add(line);
                        }
                    }
                }
            }
        }
        return result;
    }

    // Overload praktis: PlayMode.LOOP secara default (misal: "player/idle_", 0, 4 -> player/idle_0.png .. idle_3.png)
    public void registerAnimationFromSequence(String key, String basePath, int startIndex, int numFrames, float frameDuration) {
        registerAnimationFromSequence(key, basePath, startIndex, numFrames, frameDuration, Animation.PlayMode.LOOP);
    }

    // Mendaftarkan animasi dari kumpulan file PNG berurutan berdasarkan pola nama
    public void registerAnimationFromSequence(String key, String basePath, int startIndex, int numFrames, float frameDuration, Animation.PlayMode playMode) {
        TextureRegion[] frames = new TextureRegion[numFrames];

        for (int i = 0; i < numFrames; i++) {
            String filename = basePath + (startIndex + i) + ".png";
            Texture tex = loadTexture(filename);
            if (tex != null) {
                frames[i] = new TextureRegion(tex);
            } else {
                if (Gdx.app != null) {
                    Gdx.app.error("AssetManager", "Gagal memuat frame animasi: " + filename);
                }
                return;
            }
        }

        storeAnimation(key, frames, frameDuration, playMode);
    }

    // Overload untuk nama file berformat angka nol di depan (misal: "player/idle_%02d.png")
    public void registerAnimationFromFormattedSequence(String key, String formatPattern, int startIndex, int numFrames, float frameDuration, Animation.PlayMode playMode) {
        TextureRegion[] frames = new TextureRegion[numFrames];

        for (int i = 0; i < numFrames; i++) {
            String filename = String.format(formatPattern, startIndex + i);
            Texture tex = loadTexture(filename);
            if (tex != null) {
                frames[i] = new TextureRegion(tex);
            } else {
                if (Gdx.app != null) {
                    Gdx.app.error("AssetManager", "Gagal memuat frame animasi: " + filename);
                }
                return;
            }
        }

        storeAnimation(key, frames, frameDuration, playMode);
    }

    // Overload untuk membalik animasi sequence
    public void registerFlippedAnimationFromSequence(String key, String basePath, int startIndex, int numFrames, float frameDuration, Animation.PlayMode playMode, boolean flipX, boolean flipY) {
        TextureRegion[] frames = new TextureRegion[numFrames];

        for (int i = 0; i < numFrames; i++) {
            String filename = basePath + (startIndex + i) + ".png";
            Texture tex = loadTexture(filename);
            if (tex != null) {
                TextureRegion region = new TextureRegion(tex);
                region.flip(flipX, flipY);
                frames[i] = region;
            } else {
                if (Gdx.app != null) {
                    Gdx.app.error("AssetManager", "Gagal memuat frame animasi: " + filename);
                }
                return;
            }
        }

        storeAnimation(key, frames, frameDuration, playMode);
    }

    private void storeAnimation(String key, TextureRegion[] frames, float frameDuration, Animation.PlayMode playMode) {
        Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
        anim.setPlayMode(playMode);
        animationMap.put(key, anim);

        if (frames.length > 0) {
            textureRegionMap.put(key, frames[0]);
        }
    }

    private static String extractFileName(String path) {
        int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return (slash >= 0) ? path.substring(slash + 1) : path;
    }

    // ========================================================================
    // Getting Texture, Region, & Animation
    // ========================================================================

    public Texture getTexture(String filename) {
        return textureMap.get(filename);
    }

    public TextureRegion getTextureRegion(String key) {
        return textureRegionMap.get(key);
    }

    public TextureRegion getRegion(String key) {
        return getTextureRegion(key);
    }

    public Animation<TextureRegion> getAnimation(String key) {
        return animationMap.get(key);
    }

    /** Mendaftarkan {@code key} dari {@code filename} hanya jika key tersebut belum punya region. */
    private void registerFallback(String key, String filename) {
        if (!textureRegionMap.containsKey(key)) {
            registerStaticTexture(key, filename);
        }
    }

    public void init() {
        // 0. Aset branch Djito: Texture di-cache lewat getTexture(path)
        String[] flatAssets = {
            "Player/bullet_spray.png", "Player/bullet_straight.png", "Player/player.png",
            "Items/homing.png", "Items/vulcan.png",
            "Enemy/Fighter.png", "Enemy/Betty.png", "Enemy/Bouncer.png", "Enemy/Overlord.png",
            "Enemy/Bunker.png", "Enemy/Homer.png", "Enemy/Gunship.png", "Enemy/Interceptor.png",
            "Enemy/Cruiser.png", "Enemy/Dreadnought.png", "Enemy/Aethelgard.png", "Enemy/SkyFortress.png", "Enemy/LostVanguard.png",
            "Player/dih.png", "Player/dih_explosion.png", "Player/missile.png"
        };
        for (String file : flatAssets) {
            loadTexture(file);
        }

        // 1. Aset Statis (Single Frame -> Texture & TextureRegion)
        // --- Map & Player ---
        registerStaticTexture("map_main", "Background/GameMap.png");
        registerStaticTexture("map_2", "Background/GameMap2.png");
        registerStaticTexture("map_3", "Background/GameMap3.png");
        registerStaticTexture("player_vulcan", "Player/PlayerV.png");
        registerStaticTexture("player_laser", "Player/PlayerL.png");
        registerStaticTexture("player_plasma", "Player/PlayerP.png");
        registerStaticTexture("special_dih", "Player/dih.png");
        registerStaticTexture("special_dih_explosion", "Player/dih_explosion.png");
        registerStaticTexture("special_dih_small", "Player/dih_small.png");
        registerStaticTexture("special_dih_medium", "Player/dih_medium.png");
        registerStaticTexture("special_dih_big", "Player/dih_big.png");

        // --- Peluru Player ---
        registerStaticTexture("bullet_vulcan", "Bullet/Player/Vulcan.png");
        registerStaticTexture("bullet_laser", "Bullet/Player/Laser.png");
        registerStaticTexture("bullet_plasma", "Bullet/Player/Plasma.png");           // 1 file, 7x46 px (Laser = 3x46 px)

        // --- UI & Icon ---
        registerStaticTexture("star_active", "UI/GamePlay/star_active.png");
        registerStaticTexture("star_inactive", "UI/GamePlay/star_inactive.png");
        registerStaticTexture("heart_active", "UI/GamePlay/heart_active.png");
        registerStaticTexture("heart_inactive", "UI/GamePlay/heart_inactive.png");
        registerStaticTexture("Time_Icon", "UI/GamePlay/Time.png");
        registerStaticTexture("Shield_Icon", "UI/GamePlay/Shield.png");
        registerStaticTexture("Plane_Icon", "UI/GamePlay/Plane.png");
        registerStaticTexture("Rocket_Icon", "UI/GamePlay/Rocket.png");
        registerStaticTexture("Missile_Icon", "UI/GamePlay/Missile.png");

        // --- Peluru Enemy (EnemyBullet1..7) ---
        for (int i = 1; i <= 10; i++) {
            registerStaticTexture("enemy_bullet_" + i, "Bullet/Enemy/EnemyBullet" + i + ".png");
        }

        // Plasma: key lama "plasma_purple_box" dipertahankan, memakai aset yang sama (7x46 px)
        Texture plasmaTex = loadTexture("Bullet/Player/Plasma.png");
        if (plasmaTex != null && plasmaTex.getHeight() > 24) {
            // Ambil bagian inti tengah (y=10 sampai height-10) agar sambungan antar-segmen mulus tanpa garis
            registerRegion("plasma_purple_box", new TextureRegion(plasmaTex, 0, 10, plasmaTex.getWidth(), plasmaTex.getHeight() - 20));
        } else {
            registerStaticTexture("plasma_purple_box", "Bullet/Player/Plasma.png");
        }

        // --- Aset tambahan branch Djito / Bunker ---
        registerStaticTexture("special_missile", "Player/missile.png");
        registerStaticTexture("enemy_plasma", "Enemy/Plasma.png");   // peluru plasma Bunker
        registerStaticTexture("missile_bullet", "Bullet/Enemy/EnemyBullet1.png");   // peluru musuh default

        // Fallback bila aset Jaysen di atas tidak ditemukan: pakai aset lama Djito agar sprite tetap tampil.
        registerFallback("player_vulcan", "Player/player.png");
        registerFallback("player_laser", "Player/player.png");
        registerFallback("player_plasma", "Player/player.png");
        registerFallback("bullet_vulcan", "Player/bullet_spray.png");
        registerFallback("bullet_laser", "Player/bullet_straight.png");
        registerFallback("missile_bullet", "Player/bullet_spray.png");
        registerFallback("item_generic", "Items/homing.png");
        registerFallback("item_vulcan", "Items/vulcan.png");

        // --- Ability: Shield (Ability/Shield.png, grid 8x6) ---
        Texture shieldTex = loadTexture("Ability/Shield.png");
        if (shieldTex != null) {
            int tileW = shieldTex.getWidth() / 8;
            int tileH = shieldTex.getHeight() / 6;
            registerAnimationFromFullSheet("player_shield_start", "Ability/Shield.png", tileW, tileH, 0, 3, 0.05f, Animation.PlayMode.NORMAL);
            registerAnimationFromFullSheet("player_shield_loop", "Ability/Shield.png", tileW, tileH, 3, 22, 0.05f, Animation.PlayMode.LOOP);
            registerAnimationFromFullSheet("player_shield_break", "Ability/Shield.png", tileW, tileH, 32, 8, 0.05f, Animation.PlayMode.NORMAL);
        }

        // --- Item ---
        registerStaticTexture("item_box_m", "Items/BoxM/1.png");
        registerStaticTexture("item_box_s", "Items/BoxS/1.png");
        registerStaticTexture("item_boost", "Items/Boost/1.png");

        // --- Enemy: Artillery ---
        registerStaticTexture("artillery_ar1", "Entity/Enemy/Artillery/Art1.png");
        registerStaticTexture("artillery_ar2", "Entity/Enemy/Artillery/Art2.png");
        registerStaticTexture("artillery_tank1", "Entity/Enemy/Artillery/Art3.png");
        registerStaticTexture("artillery_destroy", "Entity/Artillery/Destroy.png");
        for (int i = 1; i <= 9; i++) {
            registerStaticTexture("artillery_art" + i, "Entity/Enemy/Artillery/Art" + i + ".png");
        }

        // --- Enemy: Air Forces ---
        for (int i = 1; i <= 17; i++) {
            registerStaticTexture("air_force_" + i, "Entity/Enemy/AirForces/Air" + i + ".png");
        }

        // --- Enemy: Submarine ---
        registerStaticTexture("submarine_sub1", "Entity/Enemy/Submarine/Sub1.png");
        registerStaticTexture("submarine_sub1_cannon", "Entity/Enemy/Submarine/Sub1Cannon.png");
        registerStaticTexture("submarine_sub2", "Entity/Enemy/Submarine/Sub2.png");
        registerStaticTexture("submarine_sub2_cannon", "Entity/Enemy/Submarine/Sub2Cannon.png");

        // 2. Spritesheet Tunggal (1 File PNG Multi-Frame -> Animation<TextureRegion>)
        registerAnimationFromFullSheet("explosion_2", "Explosion/Explosion2.png", 32, 32, 0.06f, Animation.PlayMode.NORMAL);   // 8 frame
        registerAnimationFromFullSheet("explosion_3", "Explosion/Explosion3.png", 128, 128, 0.06f, Animation.PlayMode.NORMAL); // 12 frame
        registerAnimationFromFullSheet("explosion_4", "Explosion/Explosion4.png", 192, 192, 0.06f, Animation.PlayMode.NORMAL); // 22 frame
        registerAnimationFromFullSheet("explosion_5", "Explosion/Explosion5.png", 48, 48, 0.05f, Animation.PlayMode.NORMAL);   // 8 frame
        registerAnimationFromFullSheet("explosion_6", "Explosion/Explosion6.png", 48, 48, 0.05f, Animation.PlayMode.NORMAL);   // 7 frame

        // 3. Animasi Berbasis Folder (Semua file .png terurut dalam 1 folder -> Animation<TextureRegion>)
        // --- Explosion ---
        registerAnimationFromFolder("explosion_1", "Explosion/Explosion1", 0.06f, Animation.PlayMode.NORMAL); // 10 frame
        registerAnimationFromFolder("explosion_blast1", "Explosion/Blast1", 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFolder("explosion_blast2", "Explosion/Blast2", 0.06f, Animation.PlayMode.NORMAL);

        // --- Enemy: Air Forces ---
        for (int i = 1; i <= 17; i++) {
            registerAnimationFromFolder("air_force_" + i + "_destroy", "Entity/Enemy/AirForces/Air" + i + "_Attacked", 0.05f, Animation.PlayMode.NORMAL);
        }
        for (int i = 1; i <= 16; i++) {
            registerAnimationFromFolder("air_force_" + i + "_attacked", "Entity/Enemy/AirForces/Air" + i + "_Attacked", 0.05f, Animation.PlayMode.NORMAL);
        }

        // --- Enemy: Artillery ---
        registerAnimationFromFolder("artillery_ar2_attack", "Entity/Enemy/Artillery/Art2_Attacked", 0.12f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("artillery_tank1_attack", "Entity/Enemy/Artillery/Art3_Attacked", 0.12f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("artillery_tank1_destroy", "Entity/Enemy/Artillery/Art3_Attacked", 0.06f, Animation.PlayMode.NORMAL);
        for (int i = 1; i <= 9; i++) {
            registerAnimationFromFolder("artillery_art" + i + "_attacked", "Entity/Enemy/Artillery/Art" + i + "_Attacked", 0.06f, Animation.PlayMode.NORMAL);
        }

        // --- Enemy: Submarine ---
        registerAnimationFromFolder("submarine_sub1_attacked", "Entity/Enemy/Submarine/Sub1_Attacked", 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFolder("submarine_sub2_attacked", "Entity/Enemy/Submarine/Sub2_Attacked", 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFolder("submarine_sub2_cannon_attacked", "Entity/Enemy/Submarine/Sub2_Can_Attacked", 0.06f, Animation.PlayMode.NORMAL);

        // --- Item ---
        registerAnimationFromFolder("item_box_m_destroy", "Items/BoxM/BoxM_Destroy", 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFolder("item_box_s_destroy", "Items/BoxS/BoxS_Destroy", 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFolder("item_bullet_laser", "Items/Bullet/Laser", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_bullet_plasma", "Items/Bullet/Plasma", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_bullet_vulcan", "Items/Bullet/Vulcan", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_fairy", "Items/Fairy", 0.10f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_h_bullet", "Items/H_Bullet", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_m_bullet", "Items/M_Bullet", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_powerup", "Items/PowerUp/UPS", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_points", "Items/PowerUp/POINTS", 0.08f, Animation.PlayMode.LOOP);

        // --- Missiles ---
        registerAnimationFromFolder("missile1", "Missiles/Missiles1", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("missile2", "Missiles/Missiles2", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("missile3", "Missiles/Missiles3", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("missile4", "Missiles/Missiles4", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("missile_bomb", "Missiles/Bomb", 0.03f, Animation.PlayMode.NORMAL);

    }

    public void dispose() {
        for (Texture texture : textureMap.values()) {
            if (texture != null) {
                texture.dispose();
            }
        }
        textureMap.clear();
        animationMap.clear();
        textureRegionMap.clear();

        instance = null;   // next getInstance() builds a fresh manager
    }
}
