package com.Vanguard.frontend.states;

import com.Vanguard.frontend.objects.bosses.Overlord;
import com.Vanguard.frontend.systems.LevelWaveManager;

/** Boss Overlord (branch Djito). Stage clear saat Overlord kalah. */
public class BossWaveState implements WaveState {
    private Overlord boss;

    public BossWaveState() {
    }

    /** Dipakai saat Load Game: boss sudah ada (dipulihkan dari save), jadi tidak di-spawn ulang. */
    public BossWaveState(Overlord existingBoss) {
        this.boss = existingBoss;
    }

    @Override
    public void onEnter(LevelWaveManager manager) {
        if (boss == null) {
            boss = (manager != null) ? manager.spawnOverlord() : null;
        }
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        if (manager == null) return;

        manager.updateActiveEnemies(delta);

        if (boss == null || boss.isDestroyed()) {
            manager.setState(new StageClearState());
        }
    }
}
