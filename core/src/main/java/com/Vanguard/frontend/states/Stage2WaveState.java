package com.Vanguard.frontend.states;

import com.Vanguard.frontend.systems.LevelWaveManager;

/** Stage 2: four waves with the new enemy types, then the (placeholder) Overlord. */
public class Stage2WaveState extends EnemyWaveState {

    @Override public int getStage() { return 2; }

    @Override
    protected int enemiesInWave(int wave) {
        return switch (wave) {
            case 1 -> 20;
            case 2 -> 26;
            case 3 -> 32;
            default -> 20;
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

    /** Interceptor weave, fighter pincers, gunship pair. */
    private void wave1(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i < 6) {                                   // interceptors from two lanes
            m.spawnInterceptor((i % 2 == 0 ? 0.3f : 0.7f) * x, y - 60f);
            spawnDelay = (i == 5) ? 1f : 0.4f;
        } else if (i < 12) {                           // interceptors at random
            m.spawnInterceptorAtRandomTop();
            spawnDelay = (i == 11) ? 2f : 0.3f;
        } else if (i < 18) {                           // fighter pincer
            m.spawnFighter(0.2f * x, y - 20f);
            m.spawnFighter(0.8f * x, y - 20f);
            spawnDelay = (i == 17) ? 2f : 0.4f;
        } else {                                       // gunship pair, one per call
            m.spawnGunship((i == 18 ? 0.3f : 0.7f) * x, y - 100f);
            spawnDelay = 1f;
        }
    }

    /** Mixed pincer, bouncers, first cruiser, lane weave, interceptor rush. */
    private void wave2(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i < 8) {
            if (i % 2 == 0) m.spawnInterceptor(0.2f * x, y - 60f);
            else m.spawnFighter(0.8f * x, y - 20f);
            spawnDelay = (i == 7) ? 1f : 0.25f;
        } else if (i < 12) {
            m.spawnBouncerAtTopCorner();
            spawnDelay = (i == 11) ? 1f : 0.3f;
        } else if (i == 12) {
            m.spawnCruiserAtRandomTop();
            spawnDelay = 2f;
        } else if (i < 20) {                           // three-lane weave
            float[] lanes = {0.2f, 0.5f, 0.8f};
            m.spawnFighter(lanes[(i - 13) % 3] * x, y - 20f);
            spawnDelay = (i == 19) ? 1f : 0.3f;
        } else if (i < 25) {
            m.spawnInterceptorAtRandomTop();
            spawnDelay = 0.25f;
        } else {
            m.spawnGunshipAtRandomTop();
        }
    }

    /** Gunship pair, homers, interceptor sweep, cruiser, rotating mix, closing Betty pair. */
    private void wave3(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i == 0) {
            m.spawnGunship(0.25f * x, y - 100f);
            m.spawnGunship(0.75f * x, y - 100f);
            spawnDelay = 1f;
        } else if (i < 7) {
            m.spawnHomerAtRandomTop();
            spawnDelay = (i == 6) ? 1f : 0.5f;
        } else if (i < 19) {                           // sweep left to right
            float k = (i - 7) / 11f;
            m.spawnInterceptor((0.1f + 0.8f * k) * x, y - 60f);
            spawnDelay = (i == 18) ? 2f : 0.25f;
        } else if (i == 19) {
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1f;
        } else if (i < 27) {                           // rotating mix
            switch (i % 4) {
                case 0 -> m.spawnHomerAtRandomTop();
                case 2 -> m.spawnBouncerAtTopCorner();
                default -> m.spawnInterceptorAtRandomTop();
            }
            spawnDelay = 0.5f;
        } else if (i < 31) {                           // fighter pincer
            m.spawnFighter(0.15f * x, y - 20f);
            m.spawnFighter(0.85f * x, y - 20f);
            spawnDelay = (i == 30) ? 1f : 0.3f;
        } else {
            m.spawnBetty(0.35f * x, 0.9f * y);
            m.spawnBetty(0.65f * x, 0.9f * y);
        }
    }

    /** Boss escort: cruiser, interceptor pincer, gunships, bouncers, homers, Betty pair. */
    private void wave4(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i == 0) {
            m.spawnCruiser(x / 2f - 50f, y - 80f);
            spawnDelay = 3f;
        } else if (i < 7) {
            m.spawnInterceptor(0.15f * x, y - 60f);
            m.spawnInterceptor(0.85f * x, y - 60f);
            spawnDelay = (i == 6) ? 1f : 0.3f;
        } else if (i < 9) {
            m.spawnGunshipAtRandomTop();
            spawnDelay = (i == 8) ? 1f : 0.35f;
        } else if (i < 13) {
            m.spawnBouncerAtTopCorner();
            spawnDelay = (i == 12) ? 1f : 0.25f;
        } else if (i < 17) {
            m.spawnHomerAtRandomTop();
            spawnDelay = (i == 16) ? 1f : 0.5f;
        } else if (i < 19) {
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1f;
        } else {
            m.spawnBetty(0.2f * x, y - 100f);
            m.spawnBetty(0.8f * x, y - 100f);
        }
    }
}
