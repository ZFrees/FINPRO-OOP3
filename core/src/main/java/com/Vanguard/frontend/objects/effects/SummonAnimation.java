package com.Vanguard.frontend.objects.effects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

/**
 * Enemy "summon in" animation: a magic circle charges up, then collapses while the enemy
 * fades and scales in, with a flash at the moment it appears.
 *
 * It knows nothing about enemy types. It only needs a centre point and a size, and it
 * reports the alpha/scale the enemy should be drawn with. Enemy.startSummon() wires it up,
 * so every Enemy subclass gets the effect for free.
 *
 *   enemy.startSummon(new SummonAnimation(textures));                         // defaults
 *   enemy.startSummon(new SummonAnimation(textures).setColor(Color.RED)       // per-enemy look
 *                                                  .setTimes(1.0f, 0.6f));
 */
public class SummonAnimation {
    private final SummonTextures textures;
    private final Color color = new Color(0.45f, 0.85f, 1f, 1f);
    private final Color tint = new Color();

    private float chargeTime = 0.7f;        // seconds the circle charges (enemy still invisible)
    private float materializeTime = 0.5f;   // seconds the enemy fades in while the circle collapses
    private float radiusMultiplier = 1.1f;  // circle radius = enemy size * this

    private float centerX, centerY, radius;
    private float time = 0f;

    public SummonAnimation(SummonTextures textures) {
        this.textures = textures;
    }

    // ---- configuration (fluent, call before start) ----
    public SummonAnimation setColor(Color color) { this.color.set(color); return this; }
    public SummonAnimation setTimes(float chargeTime, float materializeTime) {
        this.chargeTime = Math.max(0.01f, chargeTime);
        this.materializeTime = Math.max(0.01f, materializeTime);
        return this;
    }
    public SummonAnimation setRadiusMultiplier(float multiplier) { this.radiusMultiplier = multiplier; return this; }

    /** Begins the animation at a fixed point. enemySize is the larger of the enemy's width/height. */
    public void start(float centerX, float centerY, float enemySize) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = enemySize * radiusMultiplier;
        this.time = 0f;
    }

    public void update(float delta) {
        time = Math.min(chargeTime + materializeTime, time + delta);
    }

    public boolean isFinished() {
        return time >= chargeTime + materializeTime;
    }

    // ---- what the enemy should look like right now ----
    public float getEnemyAlpha() {
        return time < chargeTime ? 0f : easeOut(materializeProgress());
    }

    public float getEnemyScale() {
        return 0.4f + 0.6f * easeOut(materializeProgress());
    }

    // ---- drawing: renderBack() goes before the enemy sprite, renderFront() after ----
    public void renderBack(SpriteBatch batch) {
        if (isFinished()) return;
        float prevColor = batch.getPackedColor();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);   // additive: glowing look

        float ringRadius, alpha, glowRadius, glowAlpha;
        if (time < chargeTime) {
            float c = time / chargeTime;
            ringRadius = radius * easeOut(c);
            alpha = Math.min(1f, c * 3f);
            glowRadius = radius * (0.3f + 0.5f * c);
            glowAlpha = 0.6f * c;
        } else {
            float m = materializeProgress();
            ringRadius = radius * (1f - 0.35f * m);               // collapses onto the enemy
            alpha = 1f - m;
            glowRadius = radius * 0.8f;
            glowAlpha = 0.5f * (1f - m);
        }

        draw(batch, textures.getGlow(), glowRadius * 2f, 0f, glowAlpha, color);
        draw(batch, textures.getRing(), ringRadius * 2f, time * 180f, alpha, color);          // clockwise
        draw(batch, textures.getRing(), ringRadius * 1.3f, -time * 270f, alpha * 0.8f, color); // counter-clockwise

        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setPackedColor(prevColor);
    }

    public void renderFront(SpriteBatch batch) {
        if (time < chargeTime || isFinished()) return;
        float m = materializeProgress();
        if (m >= 0.5f) return;                                    // flash lasts the first half

        float prevColor = batch.getPackedColor();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        tint.set(color).lerp(Color.WHITE, 0.6f);
        draw(batch, textures.getGlow(), radius * 2f * (1f + 0.6f * m), 0f, 0.9f * (1f - m / 0.5f), tint);
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setPackedColor(prevColor);
    }

    // ---- helpers ----
    private float materializeProgress() {
        return MathUtils.clamp((time - chargeTime) / materializeTime, 0f, 1f);
    }

    private static float easeOut(float x) {
        float inv = 1f - x;
        return 1f - inv * inv * inv;
    }

    private void draw(SpriteBatch batch, Texture tex, float size, float rotation, float alpha, Color c) {
        if (size <= 0f || alpha <= 0f) return;
        batch.setColor(c.r, c.g, c.b, MathUtils.clamp(alpha, 0f, 1f));
        batch.draw(tex, centerX - size / 2f, centerY - size / 2f, size / 2f, size / 2f, size, size,
            1f, 1f, rotation, 0, 0, tex.getWidth(), tex.getHeight(), false, false);
    }
}
