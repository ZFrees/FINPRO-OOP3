package com.Vanguard.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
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

public class AssetManager implements Disposable {
    // 1. Instans tunggal untuk Singleton
    private static AssetManager instance;

    // 2. Cache untuk Flyweight Pattern
    private final Map<String, TextureRegion> textureRegionMap;
    private final Map<String, Animation<TextureRegion>> animationMap;
    private final Map<String, Texture> textureMap;

    // Placeholder texture untuk peluru Plasma (kotak ungu tua)
    private Texture plasmaPlaceholderTexture;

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

    // Titik akses global untuk mendapatkan instans tunggal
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

        if (Gdx.files == null || !Gdx.files.internal(filename).exists()) {
            return null;
        }

        Texture newTexture = new Texture(Gdx.files.internal(filename));
        textureMap.put(filename, newTexture);
        return newTexture;
    }

    // ========================================================================
    // Fitur 1: Baca 1 frame tunggal sebagai Texture / TextureRegion statis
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

    // Memotong satu petak tertentu dari sprite sheet pada koordinat [row][col]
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

    // Mendaftarkan serangkaian frame horizontal dari sprite sheet sebagai objek Animation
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
        // 0. Aset branch Djito (file datar di root folder assets/): Texture di-cache lewat getTexture(nama file)
        String[] flatAssets = {
            "bullet_spray.png", "bullet_straight.png", "player.png", "item.png", "vulcan.png",
            "Fighter.png", "Betty.png", "Bouncer.png", "Overlord.png",
            "dih.png", "dih_explosion.png", "missile.png"
        };
        for (String file : flatAssets) {
            loadTexture(file);
        }

        // 1. Aset Statis (Single Frame -> Texture & TextureRegion)
        registerStaticTexture("map_main", "GameMap.png");
        registerStaticTexture("player_vulcan", "PlayerV.png");
        registerStaticTexture("player_laser", "PlayerL.png");
        registerStaticTexture("player_plasma", "PlayerP.png");
        registerStaticTexture("bullet_vulcan", "Vulcan.png");
        registerStaticTexture("bullet_laser", "Laser.png");
        registerStaticTexture("special_dih", "dih.png");
        registerStaticTexture("special_dih_explosion", "dih_explosion.png");

        // =====================================================================
        // [PLACEHOLDER ASSET - KOTAK UNGU TUA UNTUK PELURU PLASMA]
        // Jika aset PNG Plasma sudah tersedia, hapus blok Pixmap di bawah ini
        // lalu ganti dengan:
        // registerStaticTexture("plasma_purple_box", "NamaFilePlasmaAnda.png");
        // =====================================================================
        if (plasmaPlaceholderTexture != null) {
            plasmaPlaceholderTexture.dispose();
        }
        Pixmap plasmaPixmap = new Pixmap(6, 18, Pixmap.Format.RGBA8888);
        plasmaPixmap.setColor(0.32f, 0.05f, 0.55f, 1.0f);
        plasmaPixmap.fill();
        plasmaPlaceholderTexture = new Texture(plasmaPixmap);
        plasmaPixmap.dispose();
        registerRegion("plasma_purple_box", new TextureRegion(plasmaPlaceholderTexture));

        registerStaticTexture("item_box_m", "Items/BoxM.png");
        registerStaticTexture("item_box_s", "Items/BoxS.png");

        registerStaticTexture("artillery_ar1", "Entity/Artillery/Ar1.png");
        registerStaticTexture("artillery_ar2", "Entity/Artillery/Ar2.png");
        registerStaticTexture("artillery_tank1", "Entity/Artillery/Tank1.png");
        registerStaticTexture("artillery_destroy", "Entity/Artillery/Destroy.png");

        for (int i = 1; i <= 17; i++) {
            registerStaticTexture("air_force_" + i, "Entity/Air_Forces/" + i + ".png");
        }

        // 1b. Fallback: bila aset baru milik Jaysen (PlayerV.png, Vulcan.png, dst.) belum ada di folder assets/,
        //     pakai aset lama dari branch Djito agar game tetap menampilkan sprite.
        registerStaticTexture("special_missile", "missile.png");
        registerFallback("player_vulcan", "player.png");
        registerFallback("player_laser", "player.png");
        registerFallback("player_plasma", "player.png");
        registerFallback("bullet_vulcan", "bullet_spray.png");
        registerFallback("bullet_laser", "bullet_straight.png");
        registerFallback("missile_bullet", "bullet_spray.png");   // peluru musuh default
        registerFallback("item_generic", "item.png");
        registerFallback("item_vulcan", "vulcan.png");

        // 2. Spritesheet Tunggal (1 File PNG Multi-Frame -> Animation<TextureRegion>)
        registerAnimationFromFullSheet("explosion_1", "Explosion/Explosion1.png", 48, 48, 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFullSheet("explosion_2", "Explosion/Explosion2.png", 48, 48, 0, 6, 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFullSheet("explosion_3", "Explosion/Explosion3.png", 112, 128, 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFullSheet("explosion_4", "Explosion/Explosion4.png", 64, 64, 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFullSheet("explosion_5", "Explosion/Explosion5.png", 80, 48, 1, 12, 0.05f, Animation.PlayMode.NORMAL);

        // 3. Animasi Berbasis Folder (Semua file .png terurut dalam 1 folder -> Animation<TextureRegion>)
        for (int i = 1; i <= 17; i++) {
            registerAnimationFromFolder("air_force_" + i + "_destroy", "Entity/Air_Forces/" + i + "_DestroyAnim", 0.05f, Animation.PlayMode.NORMAL);
        }

        registerAnimationFromFolder("artillery_ar2_attack", "Entity/Artillery/Ar2_Attack", 0.12f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("artillery_tank1_attack", "Entity/Artillery/Tank1_Attack", 0.12f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("artillery_tank1_destroy", "Entity/Artillery/Tank1_Destroy", 0.06f, Animation.PlayMode.NORMAL);

        registerAnimationFromFolder("explosion_blast1", "Explosion/Blast1", 0.06f, Animation.PlayMode.NORMAL);
        registerAnimationFromFolder("explosion_blast2", "Explosion/Blast2", 0.06f, Animation.PlayMode.NORMAL);

        registerAnimationFromFolder("item_bullet_laser", "Items/Bullet/Laser", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_bullet_plasma", "Items/Bullet/Plasma", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_bullet_vulcan", "Items/Bullet/Vulcan", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_fairy", "Items/Fairy", 0.10f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_h_bullet", "Items/H_Bullet", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_m_bullet", "Items/M_Bullet", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_powerup", "Items/PowerUp/UPS", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("item_points", "Items/PowerUp/POINTS", 0.08f, Animation.PlayMode.LOOP);

        registerAnimationFromFolder("missile1", "Missiles/Missiles1", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("missile2", "Missiles/Missiles2", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("missile3", "Missiles/Missiles3", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("missile4", "Missiles/Missiles4", 0.08f, Animation.PlayMode.LOOP);
        registerAnimationFromFolder("missile_bomb", "Missiles/Bomb", 0.03f, Animation.PlayMode.NORMAL);
    }

    @Override
    public void dispose() {
        for (Texture texture : textureMap.values()) {
            if (texture != null) {
                texture.dispose();
            }
        }
        if (plasmaPlaceholderTexture != null) {
            plasmaPlaceholderTexture.dispose();
            plasmaPlaceholderTexture = null;
        }
        textureMap.clear();
        animationMap.clear();
        textureRegionMap.clear();

        instance = null;   // getInstance() berikutnya membuat manager baru
    }
}
