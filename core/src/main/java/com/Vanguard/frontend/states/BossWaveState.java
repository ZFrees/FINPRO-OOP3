package com.Vanguard.frontend.states;

import com.Vanguard.frontend.objects.bosses.Boss;
import com.Vanguard.frontend.objects.bosses.SkyFortress;
import com.Vanguard.frontend.systems.LevelWaveManager;

public class BossWaveState implements WaveState {
    public static final int FINAL_STAGE = 5;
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
    public boolean isLeavingStage() {
        return stage < FINAL_STAGE && boss != null && boss.isDestroyed();
    }

    @Override
    public void onEnter(LevelWaveManager manager) {
        if (boss == null) {
            switch (stage) {
                case 2 -> boss = (manager != null) ? manager.spawnDreadnought() : null;
                case 3 -> boss = (manager != null) ? manager.spawnAethelgard() : null;
                case 4 -> boss = (manager != null) ? manager.spawnSkyFortress() : null;
                case 5 -> boss = (manager != null) ? manager.spawnLostVanguard() : null;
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
                if (stage >= FINAL_STAGE) {
                    manager.setState(new StageClearState());
                } else if (ShopState.shouldOpen(manager.getPlayer())) {
                    manager.setState(new ShopState(stage + 1));   // sesi belanja sebelum stage berikutnya
                } else {
                    manager.setState(EnemyWaveState.forStage(stage + 1));   // semua special sudah level 3
                }
            }
        }
    }
}
