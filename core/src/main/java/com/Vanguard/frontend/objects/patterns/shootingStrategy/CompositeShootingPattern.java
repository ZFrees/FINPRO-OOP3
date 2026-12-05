package com.Vanguard.frontend.objects.patterns.shootingStrategy;

import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.systems.BulletManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Menggabungkan beberapa ShootingPattern.
 *
 * Dua gaya pemakaian (digabung dari dua branch):
 *  - Gaya Djito : {@link #cycle()} / {@link #parallel()} lalu {@link #add}, {@link #addEvery}.
 *  - Gaya Jaysen: konstruktor publik (varargs / List) dan {@link #addPattern}; semua pola ditembakkan
 *                 bersamaan pada tiap eksekusi (sama dengan mode parallel).
 */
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

    // ---- gaya Jaysen: konstruktor publik, selalu parallel ----
    public CompositeShootingPattern(ShootingPattern... patterns) {
        this(true);
        if (patterns != null) {
            for (ShootingPattern p : patterns) addPattern(p);
        }
    }

    public CompositeShootingPattern(List<ShootingPattern> patterns) {
        this(true);
        if (patterns != null) {
            for (ShootingPattern p : patterns) addPattern(p);
        }
    }

    // ---- gaya Djito: factory ----
    public static CompositeShootingPattern cycle()    { return new CompositeShootingPattern(false); }
    public static CompositeShootingPattern parallel() { return new CompositeShootingPattern(true); }

    public CompositeShootingPattern add(ShootingPattern pattern, int shots) {
        if (pattern != null) {
            patterns.add(pattern);
            shotsPerPattern.add(Math.max(1, shots));
            every.add(1);   // keep the three lists the same length
        }
        return this;
    }

    public CompositeShootingPattern add(ShootingPattern pattern) {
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

    // ---- gaya Jaysen: addPattern / removePattern / getPatterns ----
    public CompositeShootingPattern addPattern(ShootingPattern pattern) {
        return add(pattern);
    }

    public void removePattern(ShootingPattern pattern) {
        int i = patterns.indexOf(pattern);
        if (i >= 0) {
            patterns.remove(i);
            shotsPerPattern.remove(i);
            every.remove(i);
            if (index >= patterns.size()) index = 0;
        }
    }

    public List<ShootingPattern> getPatterns() {
        return Collections.unmodifiableList(patterns);
    }

    @Override
    public void setShooterRotation(float rotationDegrees) {
        for (ShootingPattern p : patterns) p.setShooterRotation(rotationDegrees);
    }

    @Override
    public void execute(float originX, float originY, BulletManager bulletManager, boolean isPlayer) {
        if (patterns.isEmpty() || bulletManager == null) return;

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
        callCount = 0;
    }

    public int getCurrentIndex() { return index; }
}
