package com.Vanguard.frontend.objects.bosses;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bosses.Boss;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BouncingBulletMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.HomingBulletMovement;
import com.Vanguard.frontend.objects.patterns.entityStrategy.HoverPatrolMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.CompositeShootingPattern;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.List;

public class Overlord extends Boss {
    private static final float WIDTH = 96f, HEIGHT = 96f;
    private static final float TRANSITION_TIME = 1.0f;

    private final GameObject target;
    private final float screenWidth, screenHeight;
    private float invulnTimer = 0f;

    public Overlord(float x, float y, SpriteBatch batch, Texture texture,
                    GameObject target, float screenWidth, float screenHeight) {
        super(x, y, WIDTH, HEIGHT, batch, texture, "Overlord", 7500, 5000L);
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
        float holdY = screenHeight - 120f;

        switch (newPhase) {
            case 0 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 120f, 0.5f, 1f)
                    .withFirstTarget(screenWidth / 2f - WIDTH / 2f, holdY)
                    .withLookTarget(target, 270f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new AimedShot(500f, 10, target).withSpread(30f))
                    .addEvery(new AimedSpreadShot(250f, 6, 80f, 10, target)
                        .withBulletMovement(new HomingBulletMovement(List.of(target), 500f, 50f, 3f)), 4));
                setBurst(16, 0.025f, 1.5f);
            }
            case 1 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 180f, 1f, 2f)
                    .withLookTarget(target, 270f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new AimedShot(375f, 10, target).withSpread(30f))
                    .addEvery(new AimedSpreadShot(600f, 2, 60f, 10, target), 2));
                setBurst(36, 0.03f, 2.25f);
                startTransition();
            }
            case 2 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 240f, 1f, 2f)
                    .withYRange(screenHeight - 80f, screenHeight - 120f)
                    .withLookTarget(target, 270f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new AimedSpreadShot(200f, 18, 150f, 5, target))
                    .add(new AimedSpreadShot(400f, 10, 150f, 5, target))
                    .addEvery(new AimedSpreadShot(400f, 3, 150f, 10, target)
                        .withBulletMovement(new BouncingBulletMovement(0f, w, 0f, h, 4)
                            .withWalls(true, true, true, true)), 3)
                );
                setBurst(0,0,0);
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
