package com.Vanguard.frontend.objects.specials;

/** Lima special weapon yang bisa ditingkatkan di sesi belanja (maksimal level 3). */
public enum SpecialUpgrade {
    BOMB("Rocket"),
    MISSILE("Missile"),
    SHIELD("Shield"),
    SLOW_MOTION("Slow Motion"),
    WINGMAN("Wingman");

    public static final int MAX_LEVEL = 3;

    private final String label;

    SpecialUpgrade(String label) { this.label = label; }

    public String getLabel() { return label; }
}
