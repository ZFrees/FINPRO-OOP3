package com.Vanguard.frontend.objects.bosses;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.AcceleratingBulletMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.HomingBulletMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.SpiralMovement;
import com.Vanguard.frontend.objects.patterns.entityStrategy.PlayerLikeMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.AimedSpreadShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.CompositeShootingPattern;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.RingShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.SpiralShot;
import com.badlogic.gdx.graphics.Texture;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.List;
import java.util.function.Supplier;

/** Final boss: small and agile like the player. It never turns, but aims at you now and then. */
public class LostVanguard extends Boss {
    private static final float WIDTH = 33f, HEIGHT = 43f;
    private static final float TRANSITION_TIME = 1.2f;
    private static final int BULLET_DAMAGE = 2;
    private static final String VULCAN_SPRITE = "enemy_bullet_8";
    private static final String MISSILE_SPRITE = "enemy_bullet_9";
    private static final String PLASMA_SPRITE = "enemy_bullet_10";


    private final Supplier<List<Bullet>> playerBullets;

    private final GameObject target;
    private final float screenWidth, screenHeight;
    private float invulnTimer = 0f;

    public LostVanguard(float x, float y, SpriteBatch batch, Texture texture,
                   GameObject target, float screenWidth, float screenHeight, Supplier<List<Bullet>> playerBullets) {
        super(x, y, WIDTH, HEIGHT, batch, texture, "LostVanguard", 18000, 15000L);
        this.target = target;
        this.playerBullets = playerBullets;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        onPhaseChange(0);
    }

    @Override
    protected void updatePhase() {
        float hp = getHpFraction();
        if (hp < 0.33f) enterPhase(2);
        else if (hp < 0.66f) enterPhase(1);
    }

    @Override
    protected void onPhaseChange(int newPhase) {
        float minX = 30f, maxX = screenWidth - WIDTH - 30f;
        float minY = screenHeight * 0.55f;
        float maxY = screenHeight - HEIGHT - 20f;
        int d = BULLET_DAMAGE;

        switch (newPhase) {
            case 0 -> {
                setEntityMovementPattern(new PlayerLikeMovement(target, minX, maxX, minY, maxY, 170f)
                    .withDodge(playerBullets, 0.25f, 0.8f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new AimedShot(400f, d, target, VULCAN_SPRITE).withSpread(30f))
                    .addEvery(new AimedSpreadShot(250f, 6, 80f, d + 1, target), 16));
                setBurst(54, 0.035f, 2.5f);
            }
            case 1 -> {
                setEntityMovementPattern(new PlayerLikeMovement(target, minX, maxX, minY, maxY, 230f)
                    .withDodge(playerBullets, 0.16f, 1.2f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new SpiralShot(250f, d, 270f, 12f, 14, VULCAN_SPRITE))
                    .addEvery(new AimedSpreadShot(300f, 8, 60f, d, target, VULCAN_SPRITE), 8)
                    .addEvery(new AimedSpreadShot(300f, 4, 100f, d, target, MISSILE_SPRITE), 2)
                        .withBulletMovement(new HomingBulletMovement(List.of(target), 400f, 100f, 1f)
                            .withDelay(0.5f)
                            .withDuration(1f)
                            .targetAnyObject()));
                setShootTiming(0.5f, 1f, Integer.MAX_VALUE);
                setBurst(8, 0.13f, 1.0f);
                startTransition();
            }
            case 2 -> {
                setEntityMovementPattern(new PlayerLikeMovement(target, minX, maxX, minY, maxY, 300f)
                    .withDodge(playerBullets, 0.08f, 1.6f));
                setShootingPattern(CompositeShootingPattern.parallel()
                    .add(new SpiralShot(140f, d, 270f, 7f, 8, null)
                        .withBulletMovement(new SpiralMovement(30f)))
                    .add(new SpiralShot(140f, d, 270f, -7f, 8, null)
                        .withBulletMovement(new SpiralMovement(-30f)))
                    .addEvery(new RingShot(200f, 16, d).withRings(2, 110f), 10)
                    .addEvery(new AimedSpreadShot(120f, 5, 40f, d, target)
                        .withBulletMovement(new AcceleratingBulletMovement(220f, 100f, 520f)), 10));
                setShootTiming(0.4f, 1f, Integer.MAX_VALUE);
                setBurst(10, 0.1f, 0.9f);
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
