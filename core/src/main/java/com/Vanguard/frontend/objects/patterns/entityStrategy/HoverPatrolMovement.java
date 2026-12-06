package com.Vanguard.frontend.objects.patterns.entityStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.badlogic.gdx.math.MathUtils;

public class HoverPatrolMovement implements EntityMovementPattern {
    private final float minX, maxX;
    private final float speed;
    private final float slowRadius;
    private final float minHop;
    private final float minPause, maxPause;

    private float targetX, targetY;
    private float pauseTimer;
    private boolean paused = false;
    private boolean initialized = false;

    // optional: fly to a first position, then start patrolling from there
    private boolean hasFirstTarget = false;
    private float firstX, firstY;

    // optional: vary height too (default: lock to the height the enemy starts at)
    private boolean varyY = false;
    private float minY, maxY;

    //for roation
    private GameObject lookTarget;
    private float spriteFacing = 270f;   // direction the image points: 270 = down, 90 = up

    public HoverPatrolMovement(float minX, float maxX, float speed, float minPause, float maxPause) {
        this.minX = minX;
        this.maxX = maxX;
        this.speed = speed;
        this.minPause = minPause;
        this.maxPause = maxPause;
        this.slowRadius = 80f;
        this.minHop = (maxX - minX) * 0.25f;
    }

    public HoverPatrolMovement withFirstTarget(float x, float y) {
        this.hasFirstTarget = true;
        this.firstX = x;
        this.firstY = y;
        return this;
    }

    public HoverPatrolMovement withLookTarget(GameObject target, float spriteFacing) {
        this.lookTarget = target;
        this.spriteFacing = spriteFacing;
        return this;
    }

    public HoverPatrolMovement withYRange(float minY, float maxY) {
        this.varyY = true;
        this.minY = minY;
        this.maxY = maxY;
        return this;
    }

    public boolean isHovering() { return paused; }

    @Override
    public void move(GameObject entity, float delta) {
        if (entity == null) return;

        faceTarget(entity);

        if (!initialized) {
            initialized = true;
            if (hasFirstTarget) {
                targetX = firstX;
                targetY = firstY;
            } else {
                targetY = entity.getY();
                pickNextTarget(entity);
            }
        }

        if (paused) {
            pauseTimer -= delta;
            if (pauseTimer <= 0f) {
                paused = false;
                pickNextTarget(entity);
            }
            return;
        }

        float dx = targetX - entity.getX();
        float dy = targetY - entity.getY();
        float dist = (float) Math.hypot(dx, dy);

        if (dist < 1f) {                       // arrived: snap and hover
            entity.setX(targetX);
            entity.setY(targetY);
            paused = true;
            pauseTimer = MathUtils.random(minPause, maxPause);
            return;
        }

        // ease out when close, but never crawl slower than 20 units/s
        float v = Math.max(speed * Math.min(1f, dist / slowRadius), 20f);
        float step = Math.min(v * delta, dist);
        entity.setX(entity.getX() + dx / dist * step);
        entity.setY(entity.getY() + dy / dist * step);
    }

    private void faceTarget(GameObject entity) {
        if (lookTarget == null) return;

        float ex = entity.getX() + entity.getWidth() / 2f;
        float ey = entity.getY() + entity.getHeight() / 2f;
        float tx = lookTarget.getX() + lookTarget.getWidth() / 2f;
        float ty = lookTarget.getY() + lookTarget.getHeight() / 2f;

        float heading = (float) Math.toDegrees(Math.atan2(ty - ey, tx - ex));
        entity.setRotation(heading - spriteFacing);
    }

    private void pickNextTarget(GameObject entity) {
        float cx = entity.getX();
        float nx;
        int tries = 0;
        do {
            nx = MathUtils.random(minX, maxX);
            tries++;
        } while (Math.abs(nx - cx) < minHop && tries < 10);   // avoid tiny hops

        targetX = nx;
        if (varyY) targetY = MathUtils.random(minY, maxY);
        // otherwise targetY stays the same, so the enemy keeps its height
    }
}
