package com.Vanguard.frontend.objects.specials;

/** Lima special weapon yang bisa ditingkatkan (level 1-3) di sesi belanja antar-stage. */
public enum SpecialUpgrade {
    BOMB("BOM", "Button_Rocket"),
    MISSILE("MISIL", "Button_Missile"),
    SHIELD("PERISAI", "Button_Shield"),
    SLOW_MOTION("WAKTU", "Button_Time"),
    WINGMAN("PESAWAT BANTU", "Button_Plane");

    /** Level tertinggi untuk semua special weapon. */
    public static final int MAX_LEVEL = 3;

    private final String label;
    private final String buttonAsset;

    SpecialUpgrade(String label, String buttonAsset) {
        this.label = label;
        this.buttonAsset = buttonAsset;
    }

    public String getLabel() { return label; }

    /** Nama berkas tombol di assets/UI/Shop/ (tanpa .png). */
    public String getButtonAsset() { return buttonAsset; }
}
