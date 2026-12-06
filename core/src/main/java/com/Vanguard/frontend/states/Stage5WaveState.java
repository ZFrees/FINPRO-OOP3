package com.Vanguard.frontend.states;

import com.Vanguard.frontend.systems.LevelWaveManager;

public class Stage5WaveState extends EnemyWaveState {

    @Override public int getStage() { return 5; }
    @Override protected int totalWaves() { return 2; }

    @Override
    protected int enemiesInWave(int wave) {
        return 14;
    }

    @Override
    protected void spawnNext(LevelWaveManager manager) {
        float x = manager.getScreenWidth();
        float y = manager.getScreenHeight();
        if (currentWave == 1) wave1(manager, x, y);
        else wave2(manager, x, y);
    }

    private void wave1(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i < 6) {
            m.spawnInterceptor((i % 2 == 0 ? 0.3f : 0.7f) * x, y - 60f);
            spawnDelay = (i == 5) ? 1.2f : 0.3f;
        } else if (i < 10) {
            float[] lanes = {0.15f, 0.4f, 0.6f, 0.85f};
            m.spawnGunship(lanes[i - 6] * x - 26f, y - 100f);
            spawnDelay = (i == 9) ? 1.2f : 0.6f;
        } else if (i < 13) {
            m.spawnHomerAtRandomTop();
            spawnDelay = (i == 12) ? 1f : 0.4f;
        } else {
            m.spawnCruiserAtRandomTop();
        }
    }

    private void wave2(LevelWaveManager m, float x, float y) {
        int i = spawnedInWave;
        if (i == 0) {
            m.spawnCruiser(x / 2f - 50f, y - 80f);
            spawnDelay = 1f;
        } else if (i < 7) {
            m.spawnFighter(0.15f * x, y - 20f);
            m.spawnFighter(0.85f * x, y - 20f);
            spawnDelay = (i == 6) ? 1f : 0.25f;
        } else if (i < 11) {
            m.spawnBouncerAtTopCorner();
            spawnDelay = (i == 10) ? 1f : 0.25f;
        } else if (i < 13) {
            m.spawnHomerAtRandomTop();
            spawnDelay = 0.5f;
        } else {
            m.spawnBetty(0.25f * x, y - 100f);
            m.spawnBetty(0.75f * x, y - 100f);
        }
    }
}
