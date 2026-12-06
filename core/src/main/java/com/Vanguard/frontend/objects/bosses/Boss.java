package com.Vanguard.frontend.objects.bosses;

import com.Vanguard.frontend.objects.enemies.Enemy;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public abstract class Boss extends Enemy {
    protected int phase = 0;

    public Boss(float x, float y, float width, float height,
                SpriteBatch batch, Texture texture, String name, int hp, long scoreValue) {
        super(x, y, width, height, batch, texture, name, hp, scoreValue);
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        updatePhase();
    }

    protected abstract void updatePhase();

    protected void enterPhase(int newPhase) {
        if (newPhase == phase) return;
        phase = newPhase;
        onPhaseChange(newPhase);
    }

    protected abstract void onPhaseChange(int newPhase);

    public float getHpFraction() { return (float) hp / maxHp; }
    public int getPhase() { return phase; }
}
