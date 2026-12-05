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
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WingmanSupport {
    private static final float PLANE_SPEED = 450f;
    private static final int TARGET_BOMB_DROPS = 3;
    private static final int BOMB_DAMAGE = 180;   // skala Djito (sebelumnya 18)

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

            // Sprite pesawat default menghadap ke atas (+90 deg), kurangi 90 deg agar moncong mengarah ke titik target
            this.rotationDeg = (float) Math.toDegrees(Math.atan2(dy, dx)) - 90f;
        }
    }

    private static class BombEffect {
        final float x, y;
        float stateTime = 0f;
        boolean damaged = false;
        final Animation<TextureRegion> anim;

        BombEffect(float x, float y, Animation<TextureRegion> anim) {
            this.x = x;
            this.y = y;
            this.anim = anim;
        }
    }

    private final List<SupportPlane> planes = new ArrayList<>();
    private final List<BombEffect> bombs = new ArrayList<>();
    private final Animation<TextureRegion> bombAnim;
    private final Player owner;
    private final float screenW;
    private final float screenH;
    private final float dropInterval;
    private final float bombAnimSpeedMult;

    private final Circle blastCircle = new Circle();
    private final Rectangle enemyRect = new Rectangle();

    public WingmanSupport(Player owner, float screenW, float screenH) {
        this.owner = owner;
        this.screenW = screenW;
        this.screenH = screenH;

        AssetManager assets = AssetManager.getInstance();
        TextureRegion vulcanTex = assets.getTextureRegion("player_vulcan");
        TextureRegion plasmaTex = assets.getTextureRegion("player_plasma");
        this.bombAnim = assets.getAnimation("missile_bomb");

        // Hitung interval agar masing-masing pesawat menjatuhkan tepat 3 bom selama melintasi layar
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

        // Lempar bom ke-1 saat pesawat baru muncul
        for (SupportPlane p : planes) {
            spawnBombAt(p);
        }
    }

    private void spawnBombAt(SupportPlane p) {
        if (bombAnim != null && p.dropsCount < TARGET_BOMB_DROPS) {
            bombs.add(new BombEffect(p.x, p.y, bombAnim));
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
            b.stateTime += delta * bombAnimSpeedMult;

            if (!b.damaged && entities != null) {
                b.damaged = true;
                blastCircle.set(b.x, b.y, 70f);
                for (GameObject obj : entities) {
                    if (obj instanceof Enemy enemy && !enemy.isDestroyed() && enemy.isDamageable()) {
                        enemyRect.set(enemy.getX(), enemy.getY(), enemy.getWidth(), enemy.getHeight());
                        if (Intersector.overlaps(blastCircle, enemyRect)) {
                            if (enemy.takeDamage(BOMB_DAMAGE) && owner != null) {
                                owner.addScore(enemy.getScoreValue());
                            }
                        }
                    }
                }
            }

            if (b.anim.isAnimationFinished(b.stateTime)) {
                iter.remove();
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (batch == null) return;

        for (BombEffect b : bombs) {
            TextureRegion frame = b.anim.getKeyFrame(b.stateTime, false);
            if (frame != null) {
                float w = frame.getRegionWidth();
                float h = frame.getRegionHeight();
                batch.draw(frame, b.x - w / 2f, b.y - h / 2f, w, h);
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

    public boolean isFinished() {
        for (SupportPlane p : planes) {
            if (!p.finished) return false;
        }
        return bombs.isEmpty();
    }
}
