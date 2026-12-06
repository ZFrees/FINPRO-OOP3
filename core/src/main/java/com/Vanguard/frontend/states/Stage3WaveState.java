package com.Vanguard.frontend.states;

import com.Vanguard.frontend.systems.LevelWaveManager;

/**
 * Stage 3: empat wave dengan jenis musuh dan pola yang sama seperti Stage 2 (Interceptor, Fighter,
 * Gunship, Bouncer, Cruiser, Homer, Betty), tetapi jumlahnya jauh lebih banyak dan jedanya lebih rapat.
 * Setelah semua musuh wave 4 kalah, lanjut ke boss Aethelgard ({@link BossWaveState} stage 3).
 *
 * Jumlah musuh per wave (Stage 2 -> Stage 3): 20 -> 30, 26 -> 40, 32 -> 48, 20 -> 30.
 */
public class Stage3WaveState extends EnemyWaveState {

    @Override public int getStage() { return 3; }

    @Override
    protected int enemiesInWave(int wave) {
        return switch (wave) {
            case 1 -> 30;
            case 2 -> 40;
            case 3 -> 48;
            default -> 30;
        };
    }

    @Override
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

    /** Interceptor weave dan acak, fighter pincer, empat gunship, dua cruiser. */
    private void wave1(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i < 8) {                                   // interceptors from two lanes
            m.spawnInterceptor((i % 2 == 0 ? 0.3f : 0.7f) * x, y - 60f);
            spawnDelay = (i == 7) ? 1f : 0.35f;
        } else if (i < 16) {                           // interceptors at random
            m.spawnInterceptorAtRandomTop();
            spawnDelay = (i == 15) ? 1.5f : 0.25f;
        } else if (i < 24) {                           // fighter pincer
            m.spawnFighter(0.2f * x, y - 20f);
            m.spawnFighter(0.8f * x, y - 20f);
            spawnDelay = (i == 23) ? 1.5f : 0.35f;
        } else if (i < 28) {                           // four gunships across the screen
            float[] lanes = {0.2f, 0.4f, 0.6f, 0.8f};
            m.spawnGunship(lanes[i - 24] * x, y - 100f);
            spawnDelay = (i == 27) ? 1.5f : 0.8f;
        } else {                                       // two cruisers close the wave
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1f;
        }
    }

    /** Pincer campuran, bouncer, dua cruiser, lane weave, interceptor rush, dua gunship. */
    private void wave2(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i < 12) {                                  // mixed pincer
            if (i % 2 == 0) m.spawnInterceptor(0.2f * x, y - 60f);
            else m.spawnFighter(0.8f * x, y - 20f);
            spawnDelay = (i == 11) ? 1f : 0.22f;
        } else if (i < 18) {                           // corner bouncers
            m.spawnBouncerAtTopCorner();
            spawnDelay = (i == 17) ? 1f : 0.25f;
        } else if (i < 20) {                           // two cruisers
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1.5f;
        } else if (i < 32) {                           // three-lane weave
            float[] lanes = {0.2f, 0.5f, 0.8f};
            m.spawnFighter(lanes[(i - 20) % 3] * x, y - 20f);
            spawnDelay = (i == 31) ? 1f : 0.25f;
        } else if (i < 38) {                           // interceptor rush
            m.spawnInterceptorAtRandomTop();
            spawnDelay = 0.2f;
        } else {                                       // two gunships
            m.spawnGunshipAtRandomTop();
            spawnDelay = 0.8f;
        }
    }

    /** Gunship pair, banyak homer, interceptor sweep, cruiser, rotating mix, fighter pincer, Betty. */
    private void wave3(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i == 0) {
            m.spawnGunship(0.25f * x, y - 100f);
            m.spawnGunship(0.75f * x, y - 100f);
            spawnDelay = 1f;
        } else if (i < 11) {                           // ten homers
            m.spawnHomerAtRandomTop();
            spawnDelay = (i == 10) ? 1f : 0.4f;
        } else if (i < 27) {                           // sweep left to right
            float k = (i - 11) / 15f;
            m.spawnInterceptor((0.1f + 0.8f * k) * x, y - 60f);
            spawnDelay = (i == 26) ? 2f : 0.2f;
        } else if (i < 29) {                           // two cruisers
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1.5f;
        } else if (i < 41) {                           // rotating mix
            switch (i % 4) {
                case 0 -> m.spawnHomerAtRandomTop();
                case 2 -> m.spawnBouncerAtTopCorner();
                default -> m.spawnInterceptorAtRandomTop();
            }
            spawnDelay = 0.45f;
        } else if (i < 45) {                           // fighter pincer
            m.spawnFighter(0.15f * x, y - 20f);
            m.spawnFighter(0.85f * x, y - 20f);
            spawnDelay = (i == 44) ? 1f : 0.3f;
        } else if (i == 45) {                          // Betty pairs close the wave
            m.spawnBetty(0.35f * x, 0.9f * y);
            m.spawnBetty(0.65f * x, 0.9f * y);
            spawnDelay = 1f;
        } else if (i == 46) {
            m.spawnBetty(0.15f * x, 0.7f * y);
            m.spawnBetty(0.85f * x, 0.7f * y);
            spawnDelay = 1f;
        } else {
            m.spawnCruiserAtRandomTop();
        }
    }

    /** Pengawal boss: cruiser, interceptor pincer, gunship, bouncer, homer, cruiser, Betty pair. */
    private void wave4(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i == 0) {
            m.spawnCruiser(x / 2f - 50f, y - 80f);
            spawnDelay = 3f;
        } else if (i < 11) {
            m.spawnInterceptor(0.15f * x, y - 60f);
            m.spawnInterceptor(0.85f * x, y - 60f);
            spawnDelay = (i == 10) ? 1f : 0.25f;
        } else if (i < 15) {
            m.spawnGunshipAtRandomTop();
            spawnDelay = (i == 14) ? 1f : 0.3f;
        } else if (i < 21) {
            m.spawnBouncerAtTopCorner();
            spawnDelay = (i == 20) ? 1f : 0.2f;
        } else if (i < 27) {
            m.spawnHomerAtRandomTop();
            spawnDelay = (i == 26) ? 1f : 0.4f;
        } else if (i < 29) {
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1f;
        } else {
            m.spawnBetty(0.2f * x, y - 100f);
            m.spawnBetty(0.8f * x, y - 100f);
        }
    }
}
