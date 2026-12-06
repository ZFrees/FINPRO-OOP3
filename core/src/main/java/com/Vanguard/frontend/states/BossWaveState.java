package com.Vanguard.frontend.states;

import com.Vanguard.frontend.objects.bosses.Boss;
import com.Vanguard.frontend.systems.LevelWaveManager;

public class BossWaveState implements WaveState {
    /** Jumlah stage permainan; boss stage ini adalah boss terakhir. */
    public static final int FINAL_STAGE = 3;
    private static final float OUTRO_DELAY = 3f;   // seconds between boss death and the next state

    private final int stage;
    private Boss boss;
    private float outroTimer = 0f;

    public BossWaveState() { this(1, null); }
    public BossWaveState(int stage) { this(stage, null); }
    public BossWaveState(Boss existingBoss) { this(1, existingBoss); }
    public BossWaveState(int stage, Boss existingBoss) {
        this.stage = stage;
        this.boss = existingBoss;
    }

    public int getStage() { return stage; }

    /** True saat boss sudah kalah dan stage berikutnya (bukan stage clear) sedang menunggu dimulai. */
    public boolean isLeavingStage() {
        return stage < FINAL_STAGE && boss != null && boss.isDestroyed();
    }

    @Override
    public void onEnter(LevelWaveManager manager) {
        if (boss == null) {
            switch (stage) {
                case 1 -> boss = (manager != null) ? manager.spawnOverlord() : null;
                case 2 -> boss = (manager != null) ? manager.spawnDreadnought() : null;
                case 3 -> boss = (manager != null) ? manager.spawnAethelgard() : null;
                default -> boss = (manager != null) ? manager.spawnOverlord() : null;
            }
        }
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        if (manager == null) return;

        manager.updateActiveEnemies(delta);

        if (boss == null || boss.isDestroyed()) {
            outroTimer += delta;
            if (outroTimer >= OUTRO_DELAY) {
                manager.setState(stage < FINAL_STAGE ? EnemyWaveState.forStage(stage + 1) : new StageClearState());
            }
        }
    }
}
