package com.Vanguard.frontend.objects.bosses;

import com.Vanguard.frontend.objects.patterns.bulletStrategy.AcceleratingBulletMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BouncingBulletMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.SpiralMovement;
import com.Vanguard.frontend.objects.patterns.entityStrategy.HoverPatrolMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.CompositeShootingPattern;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.RingShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.SpiralShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Boss that never aims: it patrols the top of the arena and floods it with rings and spirals. */
public class Dreadnought extends Boss {
    private static final float WIDTH = 203f, HEIGHT = 181f;
    private static final float TRANSITION_TIME = 1.0f;

    private final float screenWidth, screenHeight;
    private float invulnTimer = 0f;

    public Dreadnought(float x, float y, SpriteBatch batch, Texture texture,
                       float screenWidth, float screenHeight) {
        super(x, y, WIDTH, HEIGHT, batch, texture, "Dreadnought", 10000, 5000L);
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
        float holdY = screenHeight - HEIGHT - 20f;
        float w = screenWidth, h = screenHeight;

        switch (newPhase) {
            case 0 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 90f, 1f, 2f)
                    .withFirstTarget(screenWidth / 2f - WIDTH / 2f, holdY));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new SpiralShot(250f, 1, 270f, 7f, 16, null))
                    .addEvery(new SpreadShot(300f, 7, 90f, 3), 10));
                setShootTiming(1.0f, 1f, Integer.MAX_VALUE);
                setBurst(10, 0.15f, 1.5f);
            }
            case 1 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 130f, 0.8f, 1.5f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new SpiralShot(250f, 2, 270f, 15f, 12, null)
                        .withBulletMovement(new SpiralMovement(35f)))
                    .add(new SpiralShot(250f, 2, 270f, -15f, 12, null)
                        .withBulletMovement(new SpiralMovement(-35f)))
                    .addEvery(new RingShot(300f, 20, 3), 12));
                setShootTiming(0.5f, 1f, Integer.MAX_VALUE);
                setBurst(12, 0.12f, 1.8f);
                startTransition();
            }
            case 2 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 180f, 0.6f, 1.2f)
                    .withYRange(screenHeight - HEIGHT - 60f, screenHeight - HEIGHT - 10f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new RingShot(300f, 16, 2).withRings(3, 100f))
                    .add(new SpiralShot(180f, 2, 270f, -8f, 14, null)
                        .withBulletMovement(new AcceleratingBulletMovement(120f, 60f, 320f)))
                    .addEvery(new SpreadShot(400f, 5, 120f, 2)
                        .withBulletMovement(new BouncingBulletMovement(0f, w, 0f, h, 3)
                            .withWalls(true, true, true, false)), 8));
                setShootTiming(0.4f, 1f, Integer.MAX_VALUE);
                setBurst(8, 0.15f, 1.4f);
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
