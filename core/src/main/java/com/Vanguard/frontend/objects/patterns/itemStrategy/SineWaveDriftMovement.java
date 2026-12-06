package com.Vanguard.frontend.objects.patterns.itemStrategy;

import com.Vanguard.frontend.objects.GameObject;

public class SineWaveDriftMovement implements ItemMovementPattern {
    private float fallSpeed;
    private float amplitude;
    private float frequency;
    private float elapsedTime = 0f;

    public SineWaveDriftMovement(float fallSpeed, float amplitude, float frequency) {
        this.fallSpeed = fallSpeed;
        this.amplitude = amplitude;
        this.frequency = frequency;
    }

    @Override
    public void move(GameObject item, float delta) {
        if (item == null) return;
        elapsedTime += delta;

        float horizontalVel = (float) Math.cos(elapsedTime * frequency) * amplitude * frequency;
        item.setX(item.getX() + horizontalVel * delta);
        item.setY(item.getY() - fallSpeed * delta);
    }

    public float getFallSpeed() { return fallSpeed; }
    public void setFallSpeed(float fallSpeed) { this.fallSpeed = fallSpeed; }
    public float getAmplitude() { return amplitude; }
    public void setAmplitude(float amplitude) { this.amplitude = amplitude; }
    public float getFrequency() { return frequency; }
    public void setFrequency(float frequency) { this.frequency = frequency; }
}
