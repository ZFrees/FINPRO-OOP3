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

import java.util.ArrayList;
import java.util.List;

/** Harder Dreadnought: 4 phases, denser patterns, and it summons fighters from phase 1. */
public class SkyFortress extends Boss {
    private static final float WIDTH = 230f, HEIGHT = 144f;
    private static final float TRANSITION_TIME = 1.2f;
    private static final int BULLET_DAMAGE = 2;   // match your player's HP scale (Dreadnought uses 5)

    private final float screenWidth, screenHeight;
    private float invulnTimer = 0f;

    // summoning
    private float summonInterval = 0f;   // 0 = no summoning in this phase
    private int summonCount = 0;
    private float summonTimer = 0f;
    private final List<Object[]> pendingSummons = new ArrayList<>();
    private SummonType summonType = SummonType.FIGHTER;
    public enum SummonType { FIGHTER, INTERCEPTOR };

    public SkyFortress(float x, float y, SpriteBatch batch, Texture texture,
                       float screenWidth, float screenHeight) {
        super(x, y, WIDTH, HEIGHT, batch, texture, "SkyFortress", 18000, 8000L);
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        onPhaseChange(0);
    }

    @Override
    protected void updatePhase() {
        float hp = getHpFraction();
        if (hp < 0.25f) enterPhase(3);
        else if (hp < 0.50f) enterPhase(2);
        else if (hp < 0.75f) enterPhase(1);
    }

    @Override
    protected void onPhaseChange(int newPhase) {
        float minX = 40f;
        float maxX = screenWidth - WIDTH - 40f;
        float holdY = screenHeight - HEIGHT - 20f;
        float w = screenWidth, h = screenHeight;
        int d = BULLET_DAMAGE;

        switch (newPhase) {
            case 0 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 100f, 1f, 2f)
                    .withFirstTarget(screenWidth / 2f - WIDTH / 2f, holdY));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new SpiralShot(160f, d, 270f, 6f, 18, null))
                    .addEvery(new RingShot(190f, 20, d), 10));
                setShootTiming(1.0f, 1f, Integer.MAX_VALUE);
                setBurst(10, 0.14f, 1.4f);
                setSummon(5f, 4, SummonType.FIGHTER);
            }
            case 1 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 140f, 0.8f, 1.6f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new SpiralShot(140f, d, 270f, 5f, 14, null)
                        .withBulletMovement(new SpiralMovement(30f)))
                    .add(new SpiralShot(140f, d, 270f, -5f, 14, null)
                        .withBulletMovement(new SpiralMovement(-30f)))
                    .addEvery(new SpreadShot(230f, 9, 120f, d), 12));
                setShootTiming(0.5f, 1f, Integer.MAX_VALUE);
                setBurst(12, 0.12f, 1.6f);
                setSummon(4f, 5, SummonType.FIGHTER);
                startTransition();
            }
            case 2 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 190f, 0.6f, 1.3f)
                    .withYRange(screenHeight - HEIGHT - 70f, screenHeight - HEIGHT - 10f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new RingShot(230f, 20, d).withRings(3, 110f))
                    .add(new SpiralShot(60f, d, 270f, -8f, 16, null)
                        .withBulletMovement(new AcceleratingBulletMovement(130f, 60f, 330f)))
                    .addEvery(new SpreadShot(260f, 7, 140f, d)
                        .withBulletMovement(new BouncingBulletMovement(0f, w, 0f, h, 3)
                            .withWalls(true, true, true, false)), 8));
                setShootTiming(0.4f, 1f, Integer.MAX_VALUE);
                setBurst(8, 0.14f, 1.3f);
                setSummon(5f, 3, SummonType.INTERCEPTOR);
                startTransition();
            }
            case 3 -> {
                setEntityMovementPattern(new HoverPatrolMovement(minX, maxX, 260f, 0.4f, 0.9f)
                    .withYRange(screenHeight - HEIGHT - 90f, screenHeight - HEIGHT - 10f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new RingShot(210f, 28, d).withRings(2, 120f))
                    .add(new SpiralShot(150f, d, 270f, 7f, 16, null)
                        .withBulletMovement(new SpiralMovement(40f)))
                    .add(new SpiralShot(150f, d, 270f, -7f, 16, null)
                        .withBulletMovement(new SpiralMovement(-40f)))
                    .addEvery(new SpreadShot(280f, 9, 160f, d)
                        .withBulletMovement(new BouncingBulletMovement(0f, w, 0f, h, 4)
                            .withWalls(true, true, true, false)), 6));
                setShootTiming(0.3f, 1f, Integer.MAX_VALUE);
                setBurst(6, 0.10f, 1.0f);
                setSummon(4f, 4, SummonType.INTERCEPTOR);
                startTransition();
            }
        }
        shotsFired = 0;
        shootTimer = 0f;
    }

    private void setSummon(float interval, int count, SummonType type) {
        summonInterval = interval;
        summonCount = count;
        summonType = type;
        summonTimer = interval * 0.5f;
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

        if (summonInterval > 0f && isAlive() && invulnTimer <= 0f) {
            summonTimer += delta;
            if (summonTimer >= summonInterval) {
                summonTimer = 0f;
                queueSummons();
            }
        }
    }

    private void queueSummons() {
        for (int i = 0; i < summonCount; i++) {
            float t = (summonCount == 1) ? 0.5f : (float) i / (summonCount - 1);
            float sx = x + 0.15f * WIDTH + t * 0.7f * WIDTH;
            float sy = y + 0.2f * HEIGHT;
            pendingSummons.add(new Object[] { sx, sy, summonType});
        }
    }

    public List<Object[]> pollSummons() {
        if (pendingSummons.isEmpty()) return List.of();
        List<Object[]> out = new ArrayList<>(pendingSummons);
        pendingSummons.clear();
        return out;
    }
}
