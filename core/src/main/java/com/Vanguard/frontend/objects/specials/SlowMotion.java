package com.Vanguard.frontend.objects.specials;

import com.Vanguard.frontend.objects.Player;
import com.badlogic.gdx.math.MathUtils;

public class SlowMotion {
    private static final float BASE_DURATION = 5.0f;
    private static final float LV1_TIME_SCALE = 0.35f;
    private static final float LV2_TIME_SCALE = 0.25f;
    private static final float LV3_STOP_DURATION = 3.0f;

    private final Player owner;
    private final int level;
    private final float duration;
    private float elapsed = 0f;

    public SlowMotion(Player owner, int level) {
        this.owner = owner;
        this.level = MathUtils.clamp(level, 1, 3);
        this.duration = switch (this.level) {
            case 2 -> BASE_DURATION * 1.5f;   // +50% durasi (7.5 detik)
            case 3 -> LV3_STOP_DURATION;      // Stop time selama 3 detik
            default -> BASE_DURATION;         // Level 1: 5 detik
        };
    }

    public void update(float delta) {
        if (elapsed < duration) {
            elapsed = Math.min(duration, elapsed + delta);
        }
    }

    public float getWorldTimeScale() {
        if (isFinished()) return 1.0f;
        if (level >= 3) {
            return 0.0f; // Stop Time total
        }
        float initialScale = (level == 2) ? LV2_TIME_SCALE : LV1_TIME_SCALE;
        float progress = elapsed / duration;
        return (float) (initialScale * Math.pow(1.0 / initialScale, progress));
    }

    public boolean isStopTime() {
        return !isFinished() && level >= 3;
    }

    public boolean isFinished() {
        return elapsed >= duration || (owner != null && owner.isDestroyed());
    }

    public int getLevel() {
        return level;
    }

    public float getRemainingTime() {
        return Math.max(0f, duration - elapsed);
    }

    public float getDuration() {
        return duration;
    }

    public float getElapsed() {
        return elapsed;
    }

    public void restoreElapsed(float savedElapsed) {
        this.elapsed = MathUtils.clamp(savedElapsed, 0f, duration);
    }
}
