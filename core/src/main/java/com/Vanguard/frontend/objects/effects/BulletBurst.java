package com.Vanguard.frontend.objects.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class BulletBurst {
    private static final float DURATION = 0.25f;      // seconds
    private static final float PEAK_ALPHA = 0.8f;    // lower = fainter
    private static final float END_SIZE = 50f;        // final diameter in world units

    private static Texture softCircle;

    private final float x, y, startSize;
    private float timer = 0f;

    public BulletBurst(float centerX, float centerY, float bulletSize) {
        this.x = centerX;
        this.y = centerY;
        this.startSize = bulletSize * 1.5f;
    }

    public void update(float delta) { timer += delta; }
    public boolean isFinished() { return timer >= DURATION; }

    public void render(SpriteBatch batch) {
        float t = Math.min(1f, timer / DURATION);
        float grow = 1f - (1f - t) * (1f - t);                 // fast at first, then eases out
        float size = startSize + (END_SIZE - startSize) * grow;
        float alpha = PEAK_ALPHA * (1f - t) * (1f - t);        // fades out

        batch.setColor(1f, 0.55f, 0.1f, alpha);                // orange
        batch.draw(circle(), x - size / 2f, y - size / 2f, size, size);
    }

    // white circle whose alpha falls off smoothly from the center to the edge
    private static Texture circle() {
        if (softCircle == null) {
            int s = 64;
            Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
            pm.setBlending(Pixmap.Blending.None);
            float r = s / 2f;
            for (int py = 0; py < s; py++) {
                for (int px = 0; px < s; px++) {
                    float d = (float) Math.hypot(px + 0.5f - r, py + 0.5f - r) / r;
                    float a = Math.max(0f, 1f - d);
                    pm.setColor(1f, 1f, 1f, a * a);
                    pm.drawPixel(px, py);
                }
            }
            softCircle = new Texture(pm);
            softCircle.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            pm.dispose();
        }
        return softCircle;
    }

    public static void dispose() {
        if (softCircle != null) { softCircle.dispose(); softCircle = null; }
    }
}
