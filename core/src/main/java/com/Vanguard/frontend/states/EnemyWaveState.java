package com.Vanguard.frontend.states;

import com.Vanguard.frontend.systems.LevelWaveManager;

/**
 * 8 wave musuh, lalu boss Overlord ({@link BossWaveState}). Tiap wave adalah skrip huruf, satu huruf per musuh
 * yang dimunculkan berurutan:
 *   F Fighter | B Bouncer | E Betty | K Bunker (diam) | H Homer (peluru homing)
 *   I Interceptor (cepat, berkelok) | G Gunship (melayang, 3 peluru) | T Tank (darat) | C Cruiser (berat)
 */
public class EnemyWaveState implements WaveState {
    private static final String[] WAVES = {
        "FFFFF",            // 1
        "FBFBFKF",          // 2  (+ Bunker)
        "EBHBKBHKF",        // 3  (Betty, Homer, 2 Bunker)
        "IIFIBIFIII",       // 4  Interceptor
        "TTITBTFTIKT",      // 5  Tank
        "GIIGFKIGBITG",     // 6  Gunship
        "CIIFHITTCBGIH",    // 7  Cruiser
        "ECGHIITKGHBICT"    // 8  semua jenis
    };
    private static final int TOTAL_WAVES = WAVES.length;

    private int currentWave = 1;
    private int spawnedInWave = 0;
    private float spawnTimer = 0f;

    @Override
    public void onEnter(LevelWaveManager manager) {
        currentWave = 1;
        spawnedInWave = 0;
        spawnTimer = 0f;
    }

    // ---- Save / Load ----
    public int getCurrentWave() { return currentWave; }
    public int getSpawnedInWave() { return spawnedInWave; }
    public float getSpawnTimer() { return spawnTimer; }

    /** Dipanggil setelah onEnter() agar progres wave dari save tidak ikut ter-reset. */
    public void restoreProgress(int wave, int spawned, float timer) {
        this.currentWave = Math.max(1, Math.min(TOTAL_WAVES, wave));
        this.spawnedInWave = Math.max(0, Math.min(enemiesInWave(this.currentWave), spawned));
        this.spawnTimer = Math.max(0f, timer);
    }

    private int enemiesInWave(int wave) {
        return WAVES[Math.max(1, Math.min(TOTAL_WAVES, wave)) - 1].length();
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        if (manager == null) return;

        if (spawnedInWave < enemiesInWave(currentWave)) {
            spawnTimer += delta;
            if (spawnTimer >= spawnInterval(currentWave)) {
                spawnTimer = 0f;
                spawnNext(manager);
                spawnedInWave++;
            }
        }

        manager.updateActiveEnemies(delta);

        if (spawnedInWave >= enemiesInWave(currentWave) && manager.areAllEnemiesDefeated()) {
            if (currentWave < TOTAL_WAVES) {
                currentWave++;
                spawnedInWave = 0;
                spawnTimer = 0f;
            } else {
                manager.setState(new BossWaveState());
            }
        }
    }

    /** Jeda antar kemunculan: 1.2 dtk di wave 1-3, lalu makin rapat sampai minimal 0.8 dtk. */
    private static float spawnInterval(int wave) {
        return (wave <= 3) ? 1.2f : Math.max(0.8f, 1.2f - 0.06f * (wave - 3));
    }

    private void spawnNext(LevelWaveManager manager) {
        String script = WAVES[currentWave - 1];
        char code = script.charAt(Math.min(spawnedInWave, script.length() - 1));
        switch (code) {
            case 'F' -> manager.spawnFighterAtRandomTop();
            case 'B' -> manager.spawnBouncerAtTopCorner();
            case 'E' -> manager.spawnBetty(manager.getScreenWidth() / 2f - 36f, manager.getScreenHeight() - 100f);
            case 'K' -> manager.spawnBunkerAtRandomTop();
            case 'H' -> manager.spawnHomerAtRandomTop();
            case 'I' -> manager.spawnInterceptorAtRandomTop();
            case 'G' -> manager.spawnGunshipAtRandomTop();
            case 'T' -> manager.spawnTankAtRandomTop();
            case 'C' -> manager.spawnCruiserAtRandomTop();
            default -> manager.spawnFighterAtRandomTop();
        }
    }
}
