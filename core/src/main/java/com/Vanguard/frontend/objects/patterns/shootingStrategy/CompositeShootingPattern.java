package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.systems.BulletManager;

import java.util.ArrayList;
import java.util.List;

public class CompositeShootingPattern implements ShootingPattern {
    private final List<ShootingPattern> patterns = new ArrayList<>();
    private final List<Integer> shotsPerPattern = new ArrayList<>();
    private final List<Integer> every = new ArrayList<>();   // fire when callCount % every == 0
    private final boolean parallel;

    private int index = 0;
    private int callCount = 0;
    private int shotsInCurrent = 0;

    private CompositeShootingPattern(boolean parallel) {
        this.parallel = parallel;
    }

    public static CompositeShootingPattern cycle()    { return new CompositeShootingPattern(false); }
    public static CompositeShootingPattern parallel() { return new CompositeShootingPattern(true); }

    public CompositeShootingPattern add(ShootingPattern pattern, int shots) {
        if (pattern != null) {
            patterns.add(pattern);
            shotsPerPattern.add(Math.max(1, shots));
        }
        return this;
    }

    public CompositeShootingPattern add(ShootingPattern pattern) {
        every.add(1); //sync every list
        return add(pattern, 1);
    }

    public CompositeShootingPattern addEvery(ShootingPattern pattern, int everyNthCall) {
        if (pattern != null) {
            patterns.add(pattern);
            shotsPerPattern.add(1);
            every.add(Math.max(1, everyNthCall));
        }
        return this;
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (patterns.isEmpty()) return;

        if (parallel) {
            for (int i = 0; i < patterns.size(); i++) {
                if (callCount % every.get(i) == 0) {
                    patterns.get(i).execute(originX, originY, bulletManager, isPlayer);
                }
            }
            callCount++;
            return;
        }

        patterns.get(index).execute(originX, originY, bulletManager, isPlayer);

        shotsInCurrent++;
        if (shotsInCurrent >= shotsPerPattern.get(index)) {
            shotsInCurrent = 0;
            index = (index + 1) % patterns.size();
        }
    }

    public void reset() {
        index = 0;
        shotsInCurrent = 0;
    }

    public int getCurrentIndex() { return index; }
}
