package com.Vanguard.frontend.states;

import com.Vanguard.frontend.objects.enemies.Enemy;
import com.Vanguard.frontend.systems.LevelWaveManager;

public class StageClearState implements WaveState {
    // StageClearState
    public static void destroyAll(LevelWaveManager manager) {
        if (manager == null || manager.getEnemies() == null) return;
        for (Enemy enemy : manager.getEnemies()) {
            if (enemy != null && !enemy.isDestroyed()) enemy.destroy();
        }
    }

    @Override
    public void onEnter(LevelWaveManager manager) { destroyAll(manager); }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        // Stage sudah selesai; tidak ada spawn lanjutan
    }
}
