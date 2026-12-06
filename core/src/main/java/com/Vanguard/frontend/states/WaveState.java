package com.Vanguard.frontend.states;

import com.Vanguard.frontend.systems.LevelWaveManager;

/**
 * State Pattern untuk alur stage (wave musuh -> boss -> stage clear).
 *
 * Catatan merge: file ini kosong (0 byte) di repo Jaysen sehingga proyeknya tidak bisa dikompilasi;
 * interface ini ditulis ulang dari cara LevelWaveManager, EnemyWaveState, dan StageClearState memakainya.
 */
public interface WaveState {
    void onEnter(LevelWaveManager manager);

    void update(LevelWaveManager manager, float delta);
}
