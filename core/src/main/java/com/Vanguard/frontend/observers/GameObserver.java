package com.Vanguard.frontend.observers;

public interface GameObserver {
    void onScoreChanged(long newScore);
    void onHpChanged(int currentHp);
    void onSpellCardsChanged(int currentSpellCards);
    void onPowerChanged(int currentPower);
    void onGrazeChanged(int currentGraze);
    void onLivesChanged(int currentLives);
}
