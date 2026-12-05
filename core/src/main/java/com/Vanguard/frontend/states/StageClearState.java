package com.Vanguard.frontend.states;

import com.Vanguard.frontend.objects.enemies.Enemy;
import com.Vanguard.frontend.systems.LevelWaveManager;

public class StageClearState implements WaveState {
    @Override
    public void onEnter(LevelWaveManager manager) {
        if (manager != null && manager.getEnemies() != null) {
            for (Enemy enemy : manager.getEnemies()) {
                if (enemy != null && !enemy.isDestroyed()) {
                    enemy.destroy();
                }
            }
        }
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        // Stage sudah selesai; tidak ada spawn lanjutan
    }
}
