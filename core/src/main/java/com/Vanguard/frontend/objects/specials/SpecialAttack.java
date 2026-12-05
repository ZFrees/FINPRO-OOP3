package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.List;

/**
 * One fired special in flight (a bomb, a missile barrage, ...).
 * StageFacade updates, renders and asks it to resolve its own hits against the enemies.
 */
public interface SpecialAttack {
    void update(float delta);

    void render(SpriteBatch batch);

    boolean isFinished();

    /**
     * Applies this attack's damage to the enemies in {@code entities}; points go to {@code owner}.
     * Called once per frame after {@link #update(float)}.
     */
    void checkHits(List<GameObject> entities, Player owner);
}
