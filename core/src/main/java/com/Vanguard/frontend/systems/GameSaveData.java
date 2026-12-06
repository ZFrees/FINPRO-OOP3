package com.Vanguard.frontend.systems;

import com.Vanguard.frontend.objects.Player;

import java.util.ArrayList;

/**
 * Isi file Save Game. Disimpan sebagai JSON lewat {@link SaveManager}.
 *
 * Yang disimpan: status player (HP, nyawa, spell card, skor, senjata, power-up, ...), progres wave /
 * boss, semua musuh (Fighter, Betty, Bouncer, ItemBox, Overlord) dan item di layar, serta timer spawn.
 * Yang TIDAK disimpan (sengaja): peluru yang sedang terbang, efek ledakan, serangan special / wingman
 * yang sedang berjalan, dan state internal pola gerak musuh (musuh melanjutkan gerak dari posisi tersimpan).
 */
public class GameSaveData {

    /** Naikkan angka ini bila format berubah; save versi lain akan diabaikan. */
    public static final int CURRENT_VERSION = 2;

    public int saveVersion = CURRENT_VERSION;

    public Player.State player = new Player.State();

    /** "ENEMY", "BOSS", atau "SHOP" (sesi belanja; stage = stage berikutnya). */
    public String waveState = "ENEMY";
    public int currentWave = 1;
    public int spawnedInWave = 0;
    public float waveSpawnTimer = 0f;

    public float boxSpawnTimer;
    public float randomItemTimer;
    public float slowMoElapsed;

    public ArrayList<EnemySaveData> enemies = new ArrayList<>();
    public ArrayList<ItemSaveData> items = new ArrayList<>();
    public int stage = 1;

    public GameSaveData() {
    }

    public static class EnemySaveData {
        /** Fighter, Betty, Bouncer, ItemBox, Overlord */
        public String type;
        public String name;
        public float x;
        public float y;
        public int hp;
        public int maxHp;
        public float shootTimer;
        public int shotsFired;
        public int burstCount;
        /** Khusus ItemBox */
        public boolean missileBoxM;
        public String itemDrop;

        public EnemySaveData() {
        }
    }

    public static class ItemSaveData {
        public String type;
        public float x;
        public float y;
        public float duration;

        public ItemSaveData() {
        }
    }

}
