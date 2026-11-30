package com.Vanguard.frontend.objects.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;

/**
 * Generates the two white textures the summon animation is built from, so no art files are needed:
 *  - a runic ring (dashed outer ring + thin inner ring), so a rotation is visible
 *  - a soft radial glow
 * The animation tints them with its own colour. Create ONE instance, share it between every
 * SummonAnimation, and dispose it when the game closes. To use real art later, change only this class.
 */
public class SummonTextures implements Disposable {
    private static final int SIZE = 128;

    private final Texture ring;
    private final Texture glow;

    public SummonTextures() {
        ring = buildRing();
        glow = buildGlow();
    }

    public Texture getRing() { return ring; }
    public Texture getGlow() { return glow; }

    @Override
    public void dispose() {
        ring.dispose();
        glow.dispose();
    }

    private static Texture buildRing() {
        Pixmap pm = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
        float c = (SIZE - 1) / 2f;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                float dx = x - c, dy = y - c;
                float r = (float) Math.sqrt(dx * dx + dy * dy) / c;           // 0 = centre, 1 = edge
                float turn = MathUtils.atan2(dy, dx) / MathUtils.PI2 + 0.5f;  // 0..1 around the circle

                float dash = ((turn * 12f) % 1f) < 0.65f ? 1f : 0f;           // 12 dashes with gaps
                float outer = band(r, 0.92f, 0.06f) * dash;
                float inner = band(r, 0.72f, 0.025f) * 0.8f;

                pm.setColor(1f, 1f, 1f, Math.max(outer, inner));
                pm.drawPixel(x, y);
            }
        }
        return toTexture(pm);
    }

    private static Texture buildGlow() {
        Pixmap pm = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
        float c = (SIZE - 1) / 2f;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                float dx = x - c, dy = y - c;
                float r = (float) Math.sqrt(dx * dx + dy * dy) / c;
                float a = MathUtils.clamp(1f - r, 0f, 1f);
                pm.setColor(1f, 1f, 1f, a * a);
                pm.drawPixel(x, y);
            }
        }
        return toTexture(pm);
    }

    private static float band(float r, float center, float halfWidth) {
        return MathUtils.clamp(1f - Math.abs(r - center) / halfWidth, 0f, 1f);
    }

    private static Texture toTexture(Pixmap pm) {
        Texture t = new Texture(pm);
        pm.dispose();
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return t;
    }
}
