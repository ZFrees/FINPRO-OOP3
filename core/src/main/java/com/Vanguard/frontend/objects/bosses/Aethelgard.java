package com.Vanguard.frontend.objects.bosses;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.AcceleratingBulletMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BouncingBulletMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.SpiralMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.StopAndTurnMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.CompositeShootingPattern;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.RingShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.SpiralShot;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Boss Stage 3 (sprite: Enemy/Aethelgard.png, 150x228 ditampilkan 120x182).
 *
 * Boss ini TIDAK bergerak: diam di tengah atas layar dan hanya menembak (tanpa pola gerak sama sekali).
 *
 * Boss terkuat: tiga fase yang makin rapat. Fase 1 menembak ke arah player dan cincin peluru, fase 2
 * menambah spiral dan peluru yang berhenti lalu membidik ulang, fase 3 menutup layar dengan cincin
 * berlapis, spiral yang mempercepat, dan peluru memantul.
 */
public class Aethelgard extends Boss {
    private static final float WIDTH = 120f, HEIGHT = 182f;
    private static final float TRANSITION_TIME = 1.0f;
    private static final float MUZZLE_DISTANCE = 60f;   // moncong meriam di ujung bawah kapal

    private final GameObject target;
    private final float screenWidth, screenHeight;
    private float invulnTimer = 0f;

    public Aethelgard(float x, float y, SpriteBatch batch, Texture texture,
                      GameObject target, float screenWidth, float screenHeight) {
        super(x, y, WIDTH, HEIGHT, batch, texture, "Aethelgard", 15000, 10000L);
        this.target = target;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        setMuzzle(MUZZLE_DISTANCE, 270f);
        // Posisi tetap: tengah atas layar (tidak ada movement pattern, jadi tidak pernah berpindah)
        setX((screenWidth - WIDTH) / 2f);
        setY(screenHeight - HEIGHT - 20f);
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
        float w = screenWidth, h = screenHeight;

        switch (newPhase) {
            case 0 -> {
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new AimedShot(450f, 10, target).withSpread(20f))
                    .addEvery(new RingShot(220f, 18, 5), 6));
                setShootTiming(1.0f, 1f, Integer.MAX_VALUE);
                setBurst(8, 0.12f, 1.4f);
            }
            case 1 -> {
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new SpiralShot(260f, 5, 270f, 12f, 6, null)
                        .withBulletMovement(new SpiralMovement(30f)))
                    .addEvery(new AimedSpreadShot(380f, 3, 40f, 10, target), 3)
                    .addEvery(new AimedSpreadShot(300f, 5, 70f, 5, target)
                        .withBulletMovement(StopAndTurnMovement.reaimAt(0.8f, 350f, target)), 5));
                setShootTiming(0.6f, 1f, Integer.MAX_VALUE);
                setBurst(12, 0.1f, 1.6f);
                startTransition();
            }
            case 2 -> {
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new RingShot(280f, 24, 5).withRings(3, 120f))
                    .add(new SpiralShot(180f, 5, 270f, -9f, 12, null)
                        .withBulletMovement(new AcceleratingBulletMovement(120f, 60f, 320f)))
                    .addEvery(new AimedSpreadShot(450f, 7, 70f, 10, target), 4)
                    .addEvery(new AimedSpreadShot(400f, 3, 150f, 5, target)
                        .withBulletMovement(new BouncingBulletMovement(0f, w, 0f, h, 3)
                            .withWalls(true, true, true, false)), 7));
                setShootTiming(0.4f, 1f, Integer.MAX_VALUE);
                setBurst(10, 0.12f, 1.3f);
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
