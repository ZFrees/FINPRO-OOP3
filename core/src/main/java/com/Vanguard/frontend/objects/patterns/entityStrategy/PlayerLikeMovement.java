package com.Vanguard.frontend.objects.patterns.entityStrategy;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.bullets.Bullet;
import java.util.List;
import java.util.function.Supplier;
import com.badlogic.gdx.math.MathUtils;

public class PlayerLikeMovement implements EntityMovementPattern {
    private enum Mode { TRACK, FOCUS, DASH, DRIFT }

    private final GameObject target;
    private final float minX, maxX, minY, maxY;
    private final float speed;

    private Mode mode = Mode.TRACK;
    private float modeTimer = 0f;
    private float goalX, goalY;
    private boolean initialized = false;

    //ddodge shenanigans
    private Supplier<List<Bullet>> bullets;
    private float lookahead = 0.6f;
    private float margin = 14f;
    private float dodgeSpeedMul = 1.8f;
    private float reactionTime = 0.12f;
    private float maxStamina = 2f;
    private float stamina = 1.2f;
    private boolean exhausted = false;
    private float threatTimer = 0f;

    public PlayerLikeMovement(GameObject target, float minX, float maxX,
                              float minY, float maxY, float speed) {
        this.target = target;
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
        this.speed = speed;
    }

    public PlayerLikeMovement withDodge(Supplier<List<Bullet>> bullets, float reactionTime, float maxStamina) {
        this.bullets = bullets;
        this.reactionTime = reactionTime;
        this.maxStamina = maxStamina;
        this.stamina = maxStamina;
        return this;
    }

    @Override
    public void move(GameObject entity, float delta) {
        if (entity == null) return;
        if (!initialized) {
            initialized = true;
            goalX = entity.getX();
            goalY = entity.getY();
        }

        if (tryDodge(entity, delta)) return;

        modeTimer -= delta;
        if (modeTimer <= 0f) pickMode(entity);

        float speedMul = switch (mode) {
            case TRACK -> 1f;
            case FOCUS -> 0.45f;
            case DASH -> 2.4f;
            case DRIFT -> 0.6f;
        };

        if ((mode == Mode.TRACK || mode == Mode.FOCUS) && target != null && target.isActive()) {
            goalX = MathUtils.clamp(target.getX() + target.getWidth() / 2f - entity.getWidth() / 2f,
                minX, maxX);
        }

        float dx = goalX - entity.getX();
        float dy = goalY - entity.getY();
        float dist = (float) Math.hypot(dx, dy);
        if (dist < 2f) return;

        float step = Math.min(speed * speedMul * delta, dist);
        entity.setX(entity.getX() + dx / dist * step);
        entity.setY(entity.getY() + dy / dist * step);
    }

    private void pickMode(GameObject entity) {
        float roll = MathUtils.random();
        if (roll < 0.40f) {
            mode = Mode.TRACK;
            modeTimer = MathUtils.random(0.8f, 1.6f);
        } else if (roll < 0.60f) {
            mode = Mode.FOCUS;
            modeTimer = MathUtils.random(0.6f, 1.2f);
        } else if (roll < 0.80f) {
            mode = Mode.DASH;
            goalX = MathUtils.random(minX, maxX);
            goalY = entity.getY();
            modeTimer = 0.6f;
        } else {
            mode = Mode.DRIFT;
            goalX = entity.getX();
            goalY = MathUtils.random(minY, maxY);
            modeTimer = MathUtils.random(0.8f, 1.4f);
        }
    }

    //dodging shenanigans #2
    private boolean tryDodge(GameObject entity, float delta) {
        if (bullets == null) return false;

        // stamina: dodging drains it, resting refills it; once empty, it stays tired until 40% is back
        float[] dir = threatDirection(entity);
        boolean threatened = dir != null;

        if (!threatened) {
            threatTimer = 0f;
            stamina = Math.min(maxStamina, stamina + delta * 0.5f);
            if (exhausted && stamina >= maxStamina * 0.4f) exhausted = false;
            return false;
        }

        threatTimer += delta;
        if (threatTimer < reactionTime || exhausted) return false;

        stamina -= delta;
        if (stamina <= 0f) { exhausted = true; return false; }

        float step = speed * dodgeSpeedMul * delta;
        float nx = entity.getX() + dir[0] * step;
        float ny = entity.getY() + dir[1] * step;

        // against a wall: dodge the other way instead of pinning itself
        if (nx < minX || nx > maxX) nx = entity.getX() - dir[0] * step;
        if (ny < minY || ny > maxY) ny = entity.getY() - dir[1] * step;

        entity.setX(MathUtils.clamp(nx, minX, maxX));
        entity.setY(MathUtils.clamp(ny, minY, maxY));
        return true;
    }

    private float[] threatDirection(GameObject entity) {
        List<Bullet> list = bullets.get();
        if (list == null || list.isEmpty()) return null;

        float cx = entity.getX() + entity.getWidth() / 2f;
        float cy = entity.getY() + entity.getHeight() / 2f;
        float radius = Math.max(entity.getWidth(), entity.getHeight()) / 2f + margin;

        float sumX = 0f, sumY = 0f;
        boolean any = false;

        for (Bullet b : list) {
            if (!b.isActive()) continue;
            float vx = b.getVx(), vy = b.getVy();
            float v2 = vx * vx + vy * vy;
            if (v2 < 1f) continue;

            float rx = b.getX() + b.getWidth() / 2f - cx;
            float ry = b.getY() + b.getHeight() / 2f - cy;

            float t = -(rx * vx + ry * vy) / v2;
            if (t < 0f || t > lookahead) continue;

            float px = rx + vx * t, py = ry + vy * t;
            if (Math.hypot(px, py) > radius) continue;

            float len = (float) Math.sqrt(v2);
            float nx = -vy / len, ny = vx / len;
            float side = -(px * nx + py * ny);
            if (Math.abs(side) < 0.5f) side = (cx < (minX + maxX) / 2f) ? 1f : -1f;
            float sign = Math.signum(side);

            float urgency = 1f - t / lookahead;
            sumX += nx * sign * urgency;
            sumY += ny * sign * urgency;
            any = true;
        }

        if (!any) return null;
        float m = (float) Math.hypot(sumX, sumY);
        if (m < 0.001f) return null;
        return new float[] { sumX / m, sumY / m };
    }
}
