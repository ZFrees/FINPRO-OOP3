package com.Vanguard.frontend.states;

import com.Vanguard.frontend.systems.LevelWaveManager;

/**
 * 9 wave musuh, lalu boss Overlord ({@link BossWaveState}).
 *  Wave 1-4 : rancangan spawn berskrip dari Djito (formasi + jeda per kemunculan).
 *  Wave 5-9 : skrip huruf (satu huruf per musuh, berurutan) dengan musuh baru:
 *   F Fighter | B Bouncer | E Betty | K Bunker (diam) | H Homer (peluru homing)
 *   I Interceptor (cepat, berkelok) | G Gunship (melayang, 3 peluru) | T Tank (darat) | C Cruiser (berat)
 */
public class EnemyWaveState implements WaveState {
    private static final int DJITO_WAVES = 4;
    private static final String[] SCRIPT_WAVES = {
        "IIFIBIFIII",       // 5  Interceptor
        "TTITBTFTIKT",      // 6  Tank
        "GIIGFKIGBITG",     // 7  Gunship
        "CIIFHITTCBGIH",    // 8  Cruiser
        "ECGHIITKGHBICT"    // 9  semua jenis
    };
    private static final int TOTAL_WAVES = DJITO_WAVES + SCRIPT_WAVES.length;

    private int currentWave = 1;
    private int spawnedInWave = 0;
    private float spawnTimer = 0f;
    private float spawnDelay = 2f;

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

    private int enemiesInWave(int wave) {
        return switch (wave) {
            case 1 -> 25;
            case 2 -> 30;
            case 3 -> 36;
            case 4 -> 18;
            default -> SCRIPT_WAVES[Math.min(wave, TOTAL_WAVES) - DJITO_WAVES - 1].length();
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
            if (currentWave < TOTAL_WAVES) {
                currentWave++;
                spawnedInWave = 0;
                spawnTimer = 0f;
                spawnDelay = 2f;      // breather before the next wave's first spawn
            } else {
                manager.setState(new BossWaveState());
            }
        }
    }

    private void spawnNext(LevelWaveManager manager) {
        float x = manager.getScreenWidth();
        float y = manager.getScreenHeight();
        switch (currentWave) {
            case 1 -> wave1(manager, x, y);
            case 2 -> wave2(manager, x, y);
            case 3 -> wave3(manager, x, y);
            case 4 -> wave4(manager, x, y);
            default -> scriptWave(manager);
        }
    }

    /** Wave 5-9: satu huruf per musuh; jeda antar kemunculan makin rapat (min 0,8 dtk). */
    private void scriptWave(LevelWaveManager manager) {
        String script = SCRIPT_WAVES[currentWave - DJITO_WAVES - 1];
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
        spawnDelay = Math.max(0.8f, 1.2f - 0.06f * (currentWave - 3));
    }

    private void wave1(LevelWaveManager manager, float x, float y) {
        final float GAP = 0.4f, GROUP_PAUSE = 2f;
        if (spawnedInWave < 6) {
            manager.spawnFighter(0.25f * x, y - 20f);
            spawnDelay = (spawnedInWave == 5) ? GROUP_PAUSE : GAP;
        } else if (spawnedInWave < 12) {
            manager.spawnFighter(0.75f * x, y - 20f);
            spawnDelay = (spawnedInWave == 11) ? GROUP_PAUSE : GAP;
        } else if (spawnedInWave < 24) {
            manager.spawnFighter(0.25f * x, y - 20f);
            manager.spawnFighter(0.75f * x, y - 20f);
            spawnDelay = (spawnedInWave == 23) ? GROUP_PAUSE : GAP;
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
            manager.spawnBetty(0.35f * x, y - 100f);
            manager.spawnBetty(0.65f * x, y - 100f);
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
