package com.Vanguard.frontend.states;

import com.Vanguard.frontend.systems.LevelWaveManager;

/**
 * 3 wave musuh branch Djito:
 *  wave 1 : Fighter
 *  wave 2 : Fighter + Bouncer bergantian (+1 Bunker)
 *  wave 3 : Betty (hover) + Fighter + Bouncer (+2 Bunker, 2 Homer menggantikan Fighter)
 * Setelah semua musuh wave 3 kalah, stage lanjut ke boss Overlord ({@link BossWaveState}).
 */
public class EnemyWaveState implements WaveState {
    private static final int TOTAL_WAVES = 3;
    private static final int BASE_ENEMIES = 5;
    private static final float SPAWN_INTERVAL = 1.2f;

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
        return BASE_ENEMIES + (wave - 1) * 2;   // 5, 7, 9
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        if (manager == null) return;

        if (spawnedInWave < enemiesInWave(currentWave)) {
            spawnTimer += delta;
            if (spawnTimer >= SPAWN_INTERVAL) {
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

    private void spawnNext(LevelWaveManager manager) {
        switch (currentWave) {
            case 1 -> manager.spawnFighterAtRandomTop();
            case 2 -> {
                if (spawnedInWave == 5) manager.spawnBunkerAtRandomTop();
                else if (spawnedInWave % 2 == 0) manager.spawnFighterAtRandomTop();
                else manager.spawnBouncerAtTopCorner();
            }
            default -> {
                if (spawnedInWave == 0) {
                    manager.spawnBetty(manager.getScreenWidth() / 2f - 36f, manager.getScreenHeight() - 100f);
                } else if (spawnedInWave == 4 || spawnedInWave == 7) {
                    manager.spawnBunkerAtRandomTop();
                } else if (spawnedInWave == 2 || spawnedInWave == 6) {
                    manager.spawnHomerAtRandomTop();
                } else if (spawnedInWave % 2 == 0) {
                    manager.spawnFighterAtRandomTop();
                } else {
                    manager.spawnBouncerAtTopCorner();
                }
            }
        }
    }
}
