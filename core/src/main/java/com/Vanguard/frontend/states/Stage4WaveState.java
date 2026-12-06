package com.Vanguard.frontend.states;

import com.Vanguard.frontend.systems.LevelWaveManager;

public class Stage4WaveState extends EnemyWaveState {

    @Override public int getStage() { return 4; }

    @Override
    protected int enemiesInWave(int wave) {
        return switch (wave) {
            case 1 -> 34;
            case 2 -> 44;
            case 3 -> 52;
            default -> 34;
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

    private void wave1(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i < 8) {
            m.spawnInterceptor((i % 2 == 0 ? 0.3f : 0.7f) * x, y - 60f);
            spawnDelay = (i == 7) ? 1f : 0.3f;
        } else if (i < 16) {
            m.spawnInterceptorAtRandomTop();
            spawnDelay = (i == 15) ? 1.2f : 0.2f;
        } else if (i < 24) {
            m.spawnFighter(0.2f * x, y - 20f);
            m.spawnFighter(0.8f * x, y - 20f);
            spawnDelay = (i == 23) ? 1.2f : 0.3f;
        } else if (i < 30) {
            float[] lanes = {0.1f, 0.26f, 0.42f, 0.58f, 0.74f, 0.9f};
            m.spawnGunship(lanes[i - 24] * x - 26f, y - 100f);
            spawnDelay = (i == 29) ? 1.5f : 0.6f;
        } else {
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1f;
        }
    }

    private void wave2(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i < 12) {
            if (i % 2 == 0) m.spawnInterceptor(0.2f * x, y - 60f);
            else m.spawnFighter(0.8f * x, y - 20f);
            spawnDelay = (i == 11) ? 1f : 0.2f;
        } else if (i < 20) {
            m.spawnBouncerAtTopCorner();
            spawnDelay = (i == 19) ? 1f : 0.2f;
        } else if (i < 23) {
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1.2f;
        } else if (i < 35) {
            float[] lanes = {0.2f, 0.5f, 0.8f};
            m.spawnFighter(lanes[(i - 23) % 3] * x, y - 20f);
            spawnDelay = (i == 34) ? 1f : 0.22f;
        } else if (i < 41) {
            m.spawnInterceptorAtRandomTop();
            spawnDelay = (i == 40) ? 1f : 0.18f;
        } else {
            m.spawnGunshipAtRandomTop();
            spawnDelay = 0.7f;
        }
    }

    private void wave3(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i == 0) {
            m.spawnGunship(0.25f * x, y - 100f);
            m.spawnGunship(0.75f * x, y - 100f);
            spawnDelay = 1f;
        } else if (i < 13) {
            m.spawnHomerAtRandomTop();
            spawnDelay = (i == 12) ? 1f : 0.35f;
        } else if (i < 31) {
            float k = (i - 13) / 17f;
            m.spawnInterceptor((0.1f + 0.8f * k) * x, y - 60f);
            spawnDelay = (i == 30) ? 2f : 0.18f;
        } else if (i < 34) {
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1.2f;
        } else if (i < 46) {
            switch (i % 4) {
                case 0 -> m.spawnHomerAtRandomTop();
                case 2 -> m.spawnBouncerAtTopCorner();
                default -> m.spawnInterceptorAtRandomTop();
            }
            spawnDelay = 0.4f;
        } else if (i < 50) {
            m.spawnFighter(0.15f * x, y - 20f);
            m.spawnFighter(0.85f * x, y - 20f);
            spawnDelay = (i == 49) ? 1f : 0.28f;
        } else if (i == 50) {
            m.spawnBetty(0.35f * x, 0.9f * y);
            m.spawnBetty(0.65f * x, 0.9f * y);
            spawnDelay = 1f;
        } else {
            m.spawnBetty(0.15f * x, 0.7f * y);
            m.spawnBetty(0.85f * x, 0.7f * y);
        }
    }

    private void wave4(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i == 0) {
            m.spawnCruiser(x / 2f - 50f, y - 80f);
            spawnDelay = 3f;
        } else if (i < 9) {
            m.spawnInterceptor(0.15f * x, y - 60f);
            m.spawnInterceptor(0.85f * x, y - 60f);
            spawnDelay = (i == 8) ? 1f : 0.25f;
        } else if (i < 13) {
            m.spawnGunshipAtRandomTop();
            spawnDelay = (i == 12) ? 1f : 0.3f;
        } else if (i < 19) {
            m.spawnBouncerAtTopCorner();
            spawnDelay = (i == 18) ? 1f : 0.2f;
        } else if (i < 25) {
            m.spawnHomerAtRandomTop();
            spawnDelay = (i == 24) ? 1f : 0.4f;
        } else if (i < 27) {
            m.spawnCruiserAtRandomTop();
            spawnDelay = 1f;
        } else if (i < 33) {
            m.spawnFighter(0.1f * x, y - 20f);
            m.spawnFighter(0.9f * x, y - 20f);
            spawnDelay = (i == 32) ? 2f : 0.25f;
        } else {
            m.spawnBetty(0.2f * x, y - 100f);
            m.spawnBetty(0.8f * x, y - 100f);
            m.spawnBetty(0.4f * x, 0.75f * y);
            m.spawnBetty(0.6f * x, 0.75f * y);
        }
    }
}
