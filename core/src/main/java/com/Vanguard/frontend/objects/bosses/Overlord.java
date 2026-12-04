package com.Vanguard.frontend.objects.bosses;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bosses.Boss;
import com.Vanguard.frontend.objects.patterns.entityStrategy.HoverPatrolMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Overlord extends Boss {
    private static final float WIDTH = 96f, HEIGHT = 96f;
    private static final float TRANSITION_TIME = 1.0f;

    private final GameObject target;
    private final float screenWidth, screenHeight;
    private float invulnTimer = 0f;

    public Overlord(float x, float y, SpriteBatch batch, Texture texture,
                    GameObject target, float screenWidth, float screenHeight) {
        super(x, y, WIDTH, HEIGHT, batch, texture, "Overlord", 2000, 5000L);
        this.target = target;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        onPhaseChange(0);
    }

    @Override
    protected void updatePhase() {
        float hpFraction = getHpFraction();
        if (hpFraction < 0.33f) enterPhase(2);
        else if (hpFraction < 0.66f) enterPhase(1);
    }

    @Override
    protected void onPhaseChange(int newPhase) {
        float minX = 40f;
        float maxX = screenWidth - WIDTH - 40f;
        float holdY = screenHeight - 160f;

        switch (newPhase) {
            case 0 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 120f, 0.5f, 1f)
                    .withFirstTarget(screenWidth / 2f - WIDTH / 2f, holdY)
                    .withLookTarget(target, 270f));
                setShootingPattern(new AimedShot(360f, 10, target).withSpread(20f));
                setShootTiming(1.0f, 0.3f, Integer.MAX_VALUE);
                setBurst(18, 0.025f, 2.25f);
            }
            case 1 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 180f, 1f, 2f)
                    .withLookTarget(target, 270f));
                setShootingPattern(new AimedSpreadShot(400f, 7, 60f, 10, target));
                setBurst(0,0,0);
                setShootTiming(0.5f, 1.0f, Integer.MAX_VALUE);
                startTransition();
            }
            case 2 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 240f, 0.5f, 1.2f)
                    .withYRange(screenHeight - 260f, screenHeight - 140f)
                    .withLookTarget(target, 270f));
                setShootingPattern(new AimedSpreadShot(200f, 12, 150f, 10, target));
                setShootTiming(0.3f, 0.7f, Integer.MAX_VALUE);
                setBurst(3,0.5f,1.25f);
                startTransition();
            }
        }
        shotsFired = 0;
        shootTimer = 0f;
    }

    private void startTransition() {
        invulnTimer = TRANSITION_TIME;
        setDamageable(false);
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (invulnTimer > 0f) {
            invulnTimer -= delta;
            if (invulnTimer <= 0f) setDamageable(true);
        }
    }
}
