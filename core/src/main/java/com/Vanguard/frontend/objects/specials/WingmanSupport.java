package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.Vanguard.frontend.systems.AssetManager;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WingmanSupport {
    private static final float PLANE_SPEED = 450f;
    private static final int TARGET_BOMB_DROPS = 3;

    // Skala statistik per level (1..3)
    private static final int[] LEVEL_DAMAGE = { 180, 290, 460 };
    private static final float[] LEVEL_RADIUS = { 70f, 105f, 155f };
    private static final float BIG_DIH_DROP_DURATION = 0.28f;
    private static final float DEFAULT_BIG_DIH_EXPLOSION_DURATION = 0.55f;

    private static class SupportPlane {
        float x, y, vx, vy;
        final float rotationDeg;
        final TextureRegion sprite;
        float bombTimer = 0f;
        int dropsCount = 0;
        boolean finished = false;

        SupportPlane(float startX, float startY, float targetX, float targetY, float speed, TextureRegion sprite) {
            this.x = startX;
            this.y = startY;
            this.sprite = sprite;

            float dx = targetX - startX;
            float dy = targetY - startY;
            float dist = (float) Math.hypot(dx, dy);
            this.vx = (dist > 0f) ? (dx / dist) * speed : 0f;
            this.vy = (dist > 0f) ? (dy / dist) * speed : speed;

            this.rotationDeg = (float) Math.toDegrees(Math.atan2(dy, dx)) - 90f;
        }
    }

    private static class BombEffect {
        final float x, y;
        final float rotationDeg;
        float stateTime = 0f;
        boolean damaged = false;
        final Animation<TextureRegion> anim;
        final boolean isBigDih;

        BombEffect(float x, float y, float rotationDeg, Animation<TextureRegion> anim, boolean isBigDih) {
            this.x = x;
            this.y = y;
            this.rotationDeg = rotationDeg;
            this.anim = anim;
            this.isBigDih = isBigDih;
        }
    }

    private final List<SupportPlane> planes = new ArrayList<>();
    private final List<BombEffect> bombs = new ArrayList<>();
    private final Animation<TextureRegion> bombAnim;
    private final TextureRegion bigDihRegion;
    private final Animation<TextureRegion> bigDihExplosionAnim;
    private final float bigDihExplosionDuration;

    private final Player owner;
    private final int level;
    private final int bombDamage;
    private final float blastRadius;
    private final float screenW;
    private final float screenH;
    private final float dropInterval;
    private final float bombAnimSpeedMult;

    private final Circle blastCircle = new Circle();
    private final Rectangle enemyRect = new Rectangle();

    public WingmanSupport(Player owner, float screenW, float screenH) {
        this(owner, screenW, screenH, 1);
    }

    public WingmanSupport(Player owner, float screenW, float screenH, int level) {
        this.owner = owner;
        this.level = MathUtils.clamp(level, 1, 3);
        this.bombDamage = LEVEL_DAMAGE[this.level - 1];
        this.blastRadius = LEVEL_RADIUS[this.level - 1];
        this.screenW = screenW;
        this.screenH = screenH;

        AssetManager assets = AssetManager.getInstance();
        TextureRegion vulcanTex = assets.getTextureRegion("player_vulcan");
        TextureRegion plasmaTex = assets.getTextureRegion("player_plasma");
        this.bombAnim = assets.getAnimation("missile_bomb");
        this.bigDihRegion = assets.getTextureRegion("special_dih");
        this.bigDihExplosionAnim = assets.getAnimation("explosion_1");
        this.bigDihExplosionDuration = (this.bigDihExplosionAnim != null && this.bigDihExplosionAnim.getAnimationDuration() > 0f)
            ? this.bigDihExplosionAnim.getAnimationDuration()
            : DEFAULT_BIG_DIH_EXPLOSION_DURATION;

        float totalFlightTime = (float) Math.hypot(screenW - 20f, screenH + 25f) / PLANE_SPEED;
        this.dropInterval = totalFlightTime / (TARGET_BOMB_DROPS - 0.3f);

        float rawAnimDuration = (bombAnim != null && bombAnim.getAnimationDuration() > 0f)
            ? bombAnim.getAnimationDuration()
            : 0.45f;
        this.bombAnimSpeedMult = rawAnimDuration / this.dropInterval;

        // Pesawat 1 (player_vulcan): pojok kiri bawah -> pojok kanan atas
        planes.add(new SupportPlane(10f, 10f, screenW - 10f, screenH + 35f, PLANE_SPEED, vulcanTex));
        // Pesawat 2 (player_plasma): pojok kanan bawah -> pojok kiri atas
        planes.add(new SupportPlane(screenW - 25f, 10f, 10f, screenH + 35f, PLANE_SPEED, plasmaTex));

        for (SupportPlane p : planes) {
            spawnBombAt(p);
        }
    }

    private void spawnBombAt(SupportPlane p) {
        if (p.dropsCount >= TARGET_BOMB_DROPS) return;
        boolean useBigDih = (level >= 3 && bigDihRegion != null && bigDihExplosionAnim != null);
        if (useBigDih || bombAnim != null) {
            bombs.add(new BombEffect(p.x, p.y, p.rotationDeg, bombAnim, useBigDih));
            p.dropsCount++;
        }
    }

    public void update(float delta, List<GameObject> entities) {
        for (SupportPlane p : planes) {
            if (p.finished) continue;
            p.x += p.vx * delta;
            p.y += p.vy * delta;
            p.bombTimer += delta;

            if (p.bombTimer >= dropInterval && p.dropsCount < TARGET_BOMB_DROPS) {
                p.bombTimer -= dropInterval;
                spawnBombAt(p);
            }

            if (p.y > screenH + 35f || p.x < -45f || p.x > screenW + 45f) {
                p.finished = true;
            }
        }

        Iterator<BombEffect> iter = bombs.iterator();
        while (iter.hasNext()) {
            BombEffect b = iter.next();

            if (b.isBigDih) {
                b.stateTime += delta;
                if (!b.damaged && b.stateTime >= BIG_DIH_DROP_DURATION && entities != null) {
                    b.damaged = true;
                    applyBlastDamage(b.x, b.y, entities);
                }
                if (b.stateTime >= BIG_DIH_DROP_DURATION + bigDihExplosionDuration) {
                    iter.remove();
                }
            } else {
                b.stateTime += delta * bombAnimSpeedMult;
                if (!b.damaged && entities != null) {
                    b.damaged = true;
                    applyBlastDamage(b.x, b.y, entities);
                }
                if (b.anim == null || b.anim.isAnimationFinished(b.stateTime)) {
                    iter.remove();
                }
            }
        }
    }

    private void applyBlastDamage(float bx, float by, List<GameObject> entities) {
        blastCircle.set(bx, by, blastRadius);
        for (GameObject obj : entities) {
            if (obj instanceof Enemy enemy && !enemy.isDestroyed() && enemy.isDamageable()) {
                enemyRect.set(enemy.getX(), enemy.getY(), enemy.getWidth(), enemy.getHeight());
                if (Intersector.overlaps(blastCircle, enemyRect)) {
                    if (enemy.takeDamage(bombDamage) && owner != null) {
                        owner.addScore(enemy.getScoreValue());
                    }
                }
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (batch == null) return;

        float visualScale = (level == 2) ? 1.35f : 1.0f;

        for (BombEffect b : bombs) {
            if (b.isBigDih) {
                renderBigDihEffect(batch, b);
            } else if (b.anim != null) {
                TextureRegion frame = b.anim.getKeyFrame(b.stateTime, false);
                if (frame != null) {
                    float w = frame.getRegionWidth() * visualScale;
                    float h = frame.getRegionHeight() * visualScale;
                    batch.draw(frame, b.x - w / 2f, b.y - h / 2f, w, h);
                }
            }
        }

        for (SupportPlane p : planes) {
            if (!p.finished && p.sprite != null) {
                float w = p.sprite.getRegionWidth();
                float h = p.sprite.getRegionHeight();
                batch.draw(
                    p.sprite,
                    p.x, p.y,
                    w / 2f, h / 2f,
                    w, h,
                    1f, 1f,
                    p.rotationDeg
                );
            }
        }
    }

    private void renderBigDihEffect(SpriteBatch batch, BombEffect b) {
        if (b.stateTime < BIG_DIH_DROP_DURATION) {
            float dropProgress = b.stateTime / BIG_DIH_DROP_DURATION;
            float scale = MathUtils.lerp(1.45f, 0.75f, dropProgress);
            float w = bigDihRegion.getRegionWidth();
            float h = bigDihRegion.getRegionHeight();
            batch.draw(
                bigDihRegion,
                b.x - w / 2f, b.y - h / 2f,
                w / 2f, h / 2f,
                w, h,
                scale, scale,
                b.rotationDeg
            );
        } else {
            float expElapsed = b.stateTime - BIG_DIH_DROP_DURATION;
            TextureRegion expFrame = bigDihExplosionAnim.getKeyFrame(expElapsed, false);
            if (expFrame != null) {
                float expProgress = MathUtils.clamp(expElapsed / bigDihExplosionDuration, 0f, 1f);
                float scale = MathUtils.lerp(0.85f, 1.85f, expProgress);
                float w = expFrame.getRegionWidth() * scale;
                float h = expFrame.getRegionHeight() * scale;
                batch.draw(expFrame, b.x - w / 2f, b.y - h / 2f, w, h);
            }
        }
    }

    public int getLevel() {
        return level;
    }

    public boolean isFinished() {
        for (SupportPlane p : planes) {
            if (!p.finished) return false;
        }
        return bombs.isEmpty();
    }
}
