package com.Vanguard.frontend.objects.specials;

/** One fired special in flight (a bomb, a missile barrage, ...). Main updates, renders and collides it. */
public interface SpecialAttack {
    void update(float delta);
    void render();
    boolean isFinished();
}
