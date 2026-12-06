package com.Vanguard.frontend.states;

import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.specials.SpecialUpgrade;
import com.Vanguard.frontend.systems.LevelWaveManager;

/**
 * Sesi belanja di antara dua stage: dunia dibekukan, semua peluru musuh dihapus, latar menggelap, dan
 * player memilih SATU special weapon untuk dinaikkan satu level. Special yang sudah level 3 tidak bisa
 * dipilih. Setelah memilih, state berpindah ke stage berikutnya (latar kembali terang).
 *
 * State ini tidak menjalankan wave sendiri; StageFacade membekukan dunia dan ShopMenu (UI) memanggil
 * {@link #choose}.
 */
public class ShopState implements WaveState {
    private final int nextStage;

    public ShopState(int nextStage) {
        this.nextStage = nextStage;
    }

    public int getNextStage() { return nextStage; }

    /** Sesi belanja hanya dibuka bila masih ada special weapon yang bisa ditingkatkan. */
    public static boolean shouldOpen(Player player) {
        return player != null && player.hasUpgradableSpecial();
    }

    @Override
    public void onEnter(LevelWaveManager manager) {
        if (manager != null && manager.getBulletManager() != null) {
            manager.getBulletManager().clearEnemyBullets();   // tanpa mengubahnya menjadi item
        }
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        // Tidak ada spawn selama belanja.
    }

    /** Menerapkan pilihan player (null = tidak ada yang naik) lalu lanjut ke stage berikutnya. */
    public void choose(LevelWaveManager manager, SpecialUpgrade choice) {
        if (manager == null) return;
        if (choice != null) manager.getPlayer().upgradeSpecial(choice);
        manager.setState(EnemyWaveState.forStage(nextStage));
    }
}
