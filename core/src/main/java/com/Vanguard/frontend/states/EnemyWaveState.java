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
    private static final int TOTAL_WAVES = 4;

    protected int currentWave = 1;
    protected int spawnedInWave = 0;
    protected float spawnTimer = 0f;
    protected float spawnDelay = 2f;

    /** Membuat state wave musuh untuk stage 1..3 (stage di luar rentang dianggap stage 1). */
    public static EnemyWaveState forStage(int stage) {
        return switch (stage) {
            case 2 -> new Stage2WaveState();
            case 3 -> new Stage3WaveState();
            case 4 -> new Stage4WaveState();
            case 5 -> new Stage5WaveState();
            default -> new EnemyWaveState();
        };
    }

    public int getStage() { return 1; }
    protected int totalWaves() { return TOTAL_WAVES; }
    protected WaveState nextState() { return new BossWaveState(getStage()); }

    @Override
    public void onEnter(LevelWaveManager manager) {
        currentWave = 1;
        spawnedInWave = 0;
        spawnTimer = 0f;
        spawnDelay = 2f;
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

    protected int enemiesInWave(int wave) {
        return switch (wave) {
            case 1 -> 25;
            case 2 -> 30;
            case 3 -> 36;
            default -> 18;
        };
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        if (manager == null) return;

        if (spawnedInWave < enemiesInWave(currentWave)) {
            spawnTimer += delta;
            if (spawnTimer >= spawnDelay) {
                spawnTimer = 0f;
                spawnNext(manager);
                spawnedInWave++;
            }
        }

        manager.updateActiveEnemies(delta);

        if (spawnedInWave >= enemiesInWave(currentWave) && manager.areAllEnemiesDefeated()) {
            if (currentWave < totalWaves()) {
                currentWave++;
                spawnedInWave = 0;
                spawnTimer = 0f;
                spawnDelay = 2f;
            } else {
                manager.setState(nextState());
            }
        }
    }

    protected void spawnNext(LevelWaveManager manager) {
        float x = manager.getScreenWidth();
        float y = manager.getScreenHeight();
        switch (currentWave) {
            case 1 -> wave1(manager, x, y);
            case 2 -> wave2(manager, x, y);
            case 3 -> wave3(manager, x, y);
            default -> wave4(manager, x, y);
        }
    }

    private void wave1(LevelWaveManager manager, float x, float y) {
        final float GAP = 0.4f, GROUP_PAUSE = 2f;
        if (spawnedInWave < 6) {
            manager.spawnFighter(0.25f * x, y - 20f);
            spawnDelay = (spawnedInWave == 5) ? GROUP_PAUSE : 0.5f;
        } else if (spawnedInWave < 12) {
            manager.spawnFighter(0.75f * x, y - 20f);
            spawnDelay = (spawnedInWave == 11) ? GROUP_PAUSE : 0.5f;
        } else if (spawnedInWave < 24) {
            manager.spawnFighter(0.25f * x, y - 20f);
            manager.spawnFighter(0.75f * x, y - 20f);
            spawnDelay = (spawnedInWave == 23) ? GROUP_PAUSE : 0.8f;
        } else if (spawnedInWave == 24) {
            manager.spawnBetty(0.25f * x, y - 100f);
            manager.spawnBetty(0.75f * x, y - 100f);
        }
    }

    private void wave2(LevelWaveManager manager, float x, float y) {
        int i = spawnedInWave;
        if (i < 8) {                                   // alternating pincer
            manager.spawnFighter((i % 2 == 0 ? 0.2f : 0.8f) * x, y - 20f);
            spawnDelay = (i == 7) ? 1f : 0.25f;
        } else if (i < 12) {                           // corner bouncers
            manager.spawnBouncerAtTopCorner();
            spawnDelay = (i == 11) ? 1f : 0.1f;
        } else if (i == 12) {                          // bunker holds the middle
            manager.spawnBunkerAtRandomTop();
            spawnDelay = 1f;
        } else if (i < 21) {                           // three-lane weave: left, center, right
            float[] lanes = {0.2f, 0.5f, 0.8f};
            manager.spawnFighter(lanes[(i - 13) % 3] * x, y - 20f);
            spawnDelay = (i == 20) ? 1f : 0.3f;
        } else if (i < 29) {                           // fighters and bouncers together
            if (i % 2 == 0) manager.spawnFighterAtRandomTop();
            else manager.spawnBouncerAtTopCorner();
            spawnDelay = 0.25f;
        } else {                                       // last spawn: bunker
            manager.spawnBunkerAtRandomTop();
        }
    }

    private void wave3(LevelWaveManager manager, float x, float y) {
        int i = spawnedInWave;
        if (i == 0) {                                  // Betty pair opens
            manager.spawnBetty(0.25f * x, y - 100f);
            manager.spawnBetty(0.75f * x, y - 100f);
            spawnDelay = 1f;
        } else if (i < 7) {                            // crossfire bouncers
            manager.spawnBouncerAtTopCorner();
            spawnDelay = (i == 6) ? 1f : 0.3f;
        } else if (i < 9) {                            // first homers
            manager.spawnHomerAtRandomTop();
            spawnDelay = (i == 8) ? 1f : 0.5f;
        } else if (i < 21) {                           // fighters sweep left to right
            float k = (i - 9) / 11f;
            manager.spawnFighter((0.1f + 0.8f * k) * x, y - 20f);
            spawnDelay = (i == 20) ? 1f : 0.25f;
        } else if (i < 23) {                           // two bunkers
            manager.spawnBunkerAtRandomTop();
            spawnDelay = 2f;
        } else if (i < 35) {                           // rotating mix: homer, fighter, bouncer, fighter
            switch (i % 4) {
                case 0 -> manager.spawnHomerAtRandomTop();
                case 2 -> manager.spawnBouncerAtTopCorner();
                default -> manager.spawnFighterAtRandomTop();
            }
            spawnDelay = 0.6f;
        } else {                                       // closing Betty pair, closer together
            manager.spawnBetty(0.35f * x, 0.9f * y);
            manager.spawnBetty(0.65f * x, 0.9f * y);
            manager.spawnBetty(0.15f * x, 0.7f * y);
            manager.spawnBetty(0.85f * x, 0.7f * y);
        }
    }

    private void wave4(LevelWaveManager manager, float x, float y) {
        int i = spawnedInWave;
        if (i == 0) {                                  // lone Betty announces the finale
            manager.spawnBetty(x / 2f - 36f, y - 100f);
            spawnDelay = 3f;
        } else if (i < 7) {                            // fighter pincer from both edges
            manager.spawnFighter(0.15f * x, y - 20f);
            manager.spawnFighter(0.85f * x, y - 20f);
            spawnDelay = (i == 6) ? 1f : 0.3f;
        } else if (i < 9) {                            // bunkers
            manager.spawnBunkerAtRandomTop();
            spawnDelay = (i == 8) ? 1f : 0.35f;
        } else if (i < 13) {                           // bouncers
            manager.spawnBouncerAtTopCorner();
            spawnDelay = (i == 12) ? 1f : 0.25f;
        } else if (i < 17) {                           // homers
            manager.spawnHomerAtRandomTop();
            spawnDelay = (i == 16) ? 1f : 0.5f;
        } else {                                       // final Betty pair
            manager.spawnBetty(0.2f * x, y - 100f);
            manager.spawnBetty(0.8f * x, y - 100f);
        }
    }
}
