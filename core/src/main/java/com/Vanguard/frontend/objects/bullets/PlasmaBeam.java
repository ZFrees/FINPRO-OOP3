package com.Vanguard.frontend.objects.bullets;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class PlasmaBeam {
    // =========================================================================
    // [PLACEHOLDER ASSET - KOTAK UNGU TUA]
    // Ganti pembuatan Texture ungu tua di bawah ini dengan Texture/TextureRegion
    // aset plasma milik Anda (misal: AssetManager.getInstance().getTextureRegion("..."))
    // =========================================================================
    private static Texture purplePlaceholderTexture;

    private static Texture getPurplePlaceholderTexture() {
        if (purplePlaceholderTexture == null) {
            Pixmap pixmap = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
            pixmap.setColor(0.32f, 0.05f, 0.55f, 0.92f); // Warna ungu tua sementara
            pixmap.fill();
            purplePlaceholderTexture = new Texture(pixmap);
            pixmap.dispose();
        }
        return purplePlaceholderTexture;
    }

    private final Player owner;
    private final int level;
    private final int damagePerTick;
    private float lifeTimer = 0.14f;
    private float damageTickTimer = 0f;

    private final Vector2 p0 = new Vector2();
    private final Vector2 p1 = new Vector2();
    private final Vector2 p2 = new Vector2();
    private Enemy lockedTarget;

    public PlasmaBeam(Player owner, int level, int damagePerTick, List<GameObject> entities) {
        this.owner = owner;
        this.level = Math.max(1, Math.min(Player.MAX_LEVEL, level));
        this.damagePerTick = damagePerTick;
        lockNearestEnemy(entities);
        recalculateCurve();
    }

    private void lockNearestEnemy(List<GameObject> entities) {
        if (entities == null || owner == null) return;
        float ox = owner.getX() + owner.getWidth() / 2f;
        float oy = owner.getY() + owner.getHeight();
        float bestDistSq = Float.MAX_VALUE;

        for (GameObject obj : entities) {
            if (obj instanceof Enemy enemy && !enemy.isDestroyed() && enemy.isDamageable()) {
                float ex = enemy.getX() + enemy.getWidth() / 2f;
                float ey = enemy.getY() + enemy.getHeight() / 2f;
                float dSq = Vector2.dst2(ox, oy, ex, ey);
                if (dSq < bestDistSq) {
                    bestDistSq = dSq;
                    lockedTarget = enemy;
                }
            }
        }
    }

    private void recalculateCurve() {
        float startX = owner.getX() + owner.getWidth() / 2f;
        float startY = owner.getY() + owner.getHeight();
        p0.set(startX, startY);

        if (lockedTarget != null && !lockedTarget.isDestroyed()) {
            float endX = lockedTarget.getX() + lockedTarget.getWidth() / 2f;
            float endY = lockedTarget.getY() + lockedTarget.getHeight() / 2f;
            p2.set(endX, endY);

            // Titik kontrol kurva melengkung keluar seperti Raiden X Plasma
            float curveOffset = (endX >= startX) ? 95f : -95f;
            p1.set((startX + endX) / 2f + curveOffset, Math.max(startY, endY) + 45f);
        } else {
            float topY = (Gdx.graphics != null && Gdx.graphics.getHeight() > 0) ? Gdx.graphics.getHeight() : 480f;
            p1.set(startX, (startY + topY) / 2f);
            p2.set(startX, topY);
        }
    }

    public void update(float delta, List<GameObject> entities) {
        lifeTimer -= delta;
        damageTickTimer -= delta;

        if (lockedTarget == null || lockedTarget.isDestroyed()) {
            lockNearestEnemy(entities);
        }
        recalculateCurve();

        if (damageTickTimer <= 0f && entities != null) {
            damageTickTimer = 0.06f;
            applyBeamDamage(entities);
        }
    }

    private void applyBeamDamage(List<GameObject> entities) {
        float beamHalfWidth = getBeamWidth() * 0.6f;
        int segments = 24;
        for (int s = 1; s <= segments; s++) {
            float t = s / (float) segments;
            float bx = evalBezier(p0.x, p1.x, p2.x, t);
            float by = evalBezier(p0.y, p1.y, p2.y, t);

            for (GameObject obj : entities) {
                if (obj instanceof Enemy enemy && !enemy.isDestroyed() && enemy.isDamageable()) {
                    if (bx + beamHalfWidth >= enemy.getX()
                        && bx - beamHalfWidth <= enemy.getX() + enemy.getWidth()
                        && by + beamHalfWidth >= enemy.getY()
                        && by - beamHalfWidth <= enemy.getY() + enemy.getHeight()) {
                        if (enemy.takeDamage(damagePerTick)) {
                            owner.addScore(enemy.getScoreValue());
                        }
                    }
                }
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (batch == null || isFinished()) return;

        // [PLACEHOLDER ASSET] Menggunakan kotak ungu tua sepanjang kurva lengkung Plasma
        Texture tex = getPurplePlaceholderTexture();
        TextureRegion segRegion = new TextureRegion(tex);

        float beamWidth = getBeamWidth();
        int segments = 28;
        float prevX = p0.x;
        float prevY = p0.y;

        Color prevColor = batch.getColor();
        for (int i = 1; i <= segments; i++) {
            float t = i / (float) segments;
            float currX = evalBezier(p0.x, p1.x, p2.x, t);
            float currY = evalBezier(p0.y, p1.y, p2.y, t);

            float dx = currX - prevX;
            float dy = currY - prevY;
            float segLen = (float) Math.hypot(dx, dy) + 3f;
            float angleDeg = (float) Math.toDegrees(Math.atan2(dy, dx));

            // Lapisan luar ungu tua & inti ungu terang di tengah
            batch.setColor(0.35f, 0.05f, 0.60f, 0.85f);
            batch.draw(segRegion,
                prevX, prevY - beamWidth / 2f,
                0f, beamWidth / 2f,
                segLen, beamWidth,
                1f, 1f, angleDeg);

            batch.setColor(0.75f, 0.35f, 0.95f, 0.90f);
            float coreW = beamWidth * 0.42f;
            batch.draw(segRegion,
                prevX, prevY - coreW / 2f,
                0f, coreW / 2f,
                segLen, coreW,
                1f, 1f, angleDeg);

            prevX = currX;
            prevY = currY;
        }
        batch.setColor(prevColor);
    }

    private float getBeamWidth() {
        // Level 1 selebar laser dasar (~6px), melebar bertahap hingga ~24px di level 10
        return 6f + (level - 1) * 2.0f;
    }

    private static float evalBezier(float a, float b, float c, float t) {
        float u = 1f - t;
        return u * u * a + 2f * u * t * b + t * t * c;
    }

    public boolean isFinished() {
        return lifeTimer <= 0f || owner == null || owner.isDestroyed();
    }

    public static void disposePlaceholder() {
        if (purplePlaceholderTexture != null) {
            purplePlaceholderTexture.dispose();
            purplePlaceholderTexture = null;
        }
    }
}
