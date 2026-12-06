package com.Vanguard.frontend.states;

import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.specials.SpecialUpgrade;
import com.Vanguard.frontend.systems.LevelWaveManager;

/**
 * Sesi belanja antar stage: setelah boss kalah, semua musuh dan peluru musuh dihapus, latar menjadi
 * hitam, dan player memilih satu special weapon untuk dinaikkan satu level. Setelah memilih, stage
 * berikutnya dimulai (latar muncul perlahan dari hitam).
 */
public class ShopState implements WaveState {
    private final int nextStage;
    private boolean chosen = false;

    public ShopState(int nextStage) {
        this.nextStage = Math.max(2, nextStage);
    }

    public int getNextStage() { return nextStage; }

    @Override
    public void onEnter(LevelWaveManager manager) {
        StageClearState.destroyAll(manager);
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        // Menunggu pilihan player (lihat UI/ShopMenu dan StageFacade.completeShop)
    }

    /** Menaikkan special weapon pilihan (null = lewati) lalu memulai stage berikutnya. */
    public void choose(LevelWaveManager manager, SpecialUpgrade choice) {
        if (chosen || manager == null) return;
        chosen = true;
        Player player = manager.getPlayer();
        if (player != null && choice != null) player.upgradeSpecial(choice);
        manager.setState(EnemyWaveState.forStage(nextStage));
    }
}
