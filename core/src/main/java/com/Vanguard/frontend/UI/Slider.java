package com.Vanguard.frontend.systems;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

public class Slider {

    private static final float GRAB_PADDING = 18f;

    private final Rectangle track = new Rectangle();
    private final Rectangle grabArea = new Rectangle();

    private final float knobWidth;
    private final float knobHeight;

    private float value;
    private boolean dragging = false;
    private boolean drawTrack = false;

    public Slider(float x, float y, float width, float height, float initialValue) {
        this(x, y, width, height, 20f, 28f, initialValue);
    }

    public Slider(
        float x, float y, float width, float height,
        float knobWidth, float knobHeight, float initialValue
    ) {
        track.set(x, y, width, height);
        grabArea.set(
            x - GRAB_PADDING,
            y - GRAB_PADDING,
            width + GRAB_PADDING * 2f,
            height + GRAB_PADDING * 2f
        );

        this.knobWidth = knobWidth;
        this.knobHeight = knobHeight;
        this.value = MathUtils.clamp(initialValue, 0f, 1f);
    }

    public void update(float touchX, float touchY, boolean pressed, boolean justPressed) {

        if (justPressed && grabArea.contains(touchX, touchY)) {
            dragging = true;
        }

        if (!pressed) {
            dragging = false;
        }

        if (dragging) {
            value = MathUtils.clamp((touchX - track.x) / track.width, 0f, 1f);
        }
    }

    public void draw(SpriteBatch batch, Texture knobTexture, Texture pixel) {

        if (drawTrack) {
            batch.setColor(0.2f, 0.2f, 0.3f, 1f);
            batch.draw(pixel, track.x, track.y, track.width, track.height);

            batch.setColor(0.2f, 0.8f, 1f, 1f);
            batch.draw(pixel, track.x, track.y, track.width * value, track.height);

            batch.setColor(1f, 1f, 1f, 1f);
        }

        float knobX = track.x + track.width * value - knobWidth / 2f;
        float knobY = track.y + track.height / 2f - knobHeight / 2f;

        if (knobTexture != null) {
            batch.draw(knobTexture, knobX, knobY, knobWidth, knobHeight);
        } else {
            batch.draw(pixel, knobX, knobY, knobWidth, knobHeight);
        }
    }

    public float getValue() {
        return value;
    }

    public void setValue(float newValue) {
        if (!dragging) {
            value = MathUtils.clamp(newValue, 0f, 1f);
        }
    }

    public boolean isDragging() {
        return dragging;
    }

    public Rectangle getTrack() {
        return track;
    }

    public void setDrawTrack(boolean drawTrack) {
        this.drawTrack = drawTrack;
    }
}
