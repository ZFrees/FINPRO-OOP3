package com.Vanguard.frontend.objects;

import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.FantasySealMovement;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.HomingBulletMovement;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.FrontShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.VFormationShot;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.VMissileShot;
import com.Vanguard.frontend.objects.specials.BombWeapon;
import com.Vanguard.frontend.objects.specials.MissileWeapon;
import com.Vanguard.frontend.objects.specials.Shield;
import com.Vanguard.frontend.objects.specials.SlowMotion;
import com.Vanguard.frontend.objects.specials.SpecialAttack;
import com.Vanguard.frontend.objects.specials.SpecialUpgrade;
import com.Vanguard.frontend.objects.specials.SpecialWeapon;
import com.Vanguard.frontend.objects.specials.WingmanSupport;
import com.Vanguard.frontend.observers.GameObserver;
import com.Vanguard.frontend.systems.AssetManager;
import com.Vanguard.frontend.systems.AudioManager;
import com.Vanguard.frontend.systems.BulletManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;

public class Player extends EntityShooter {
    public enum PowerUpAbility {
        SHIELD,
        SLOW_MOTION,
        WINGMAN_SUPPORT,
        ROCKET,
        MISSILE
    }

    private static final class AfterimageNode {
        final float x;
        final float y;

        AfterimageNode(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    public static final int MAX_PLAYER_HP = 7;
    public static final int MAX_POWERUP_STACK = 5;
    public static final int MAX_ABILITY_LEVEL = 3;
    public static final float BOOST_DURATION = 3.5f;

    /** Damage peluru musuh dalam skala HP 7 (1-3). Nilai skala lama (>=10) tetap dikonversi. */
    public static int bulletDamageToHp(int enemyDamage) {
        int hp = enemyDamage >= 10 ? Math.round(enemyDamage / 10f) : enemyDamage;
        return Math.max(1, Math.min(3, hp));
    }

    public static int contactDamageToHp(int enemyDamage) {
        return Math.max(1, Math.min(3, Math.round(enemyDamage / 25f)));
    }

    // Konfigurasi Afterimage Trail saat Slow Motion aktif
    private static final int MAX_AFTERIMAGES = 3;
    private static final float AFTERIMAGE_SAMPLE_INTERVAL = 0.035f;
    private static final float[] AFTERIMAGE_ALPHAS = { 0.14f, 0.28f, 0.46f };

    private String name = "Vanguard";
    private int hp;
    private int maxHp;
    private int lives = 3;
    private int spellCards = 3;
    private int power;
    private float speed;
    private long score;
    private int grazeCount = 0;
    private float invulnerableTimer = 0f;
    private boolean focused = false;
    private float spawnX;
    private float spawnY;
    private float lastBullet;
    private float lastPlasmaSound = 0.15f;
    private float lastMissile = 0.45f;
    private float lastSpecial = 10f;

    private SpriteBatch batch;
    private Texture texture;
    private Texture bulletTexture;
    private final List<SpecialWeapon> specialWeapons = new ArrayList<>();
    private int specialIndex = 0;
    private final List<GameObserver> observers = new ArrayList<>();
    private final List<SpecialAttack> activeAbilityAttacks = new ArrayList<>();

    public static final int MAX_LEVEL = 10;
    private static final float MAX_SPREAD_DEG = 120f;
    private static final float BULLET_SPEED = 800f;
    private static final int BULLET_DAMAGE = 10;
    private static final float FIRE_INTERVAL = 0.15f;
    private static final float PLASMA_FIRE_INTERVAL = 0.016f;
    private static final float MISSILE_INTERVAL = 0.45f;

    private static final float STRAIGHT_SPEED = 800f;
    private static final float STRAIGHT_SPACING = 3f;
    private static final String STRAIGHT_SPRITE = "bullet_laser";
    private static final String PLASMA_SPRITE = "plasma_purple_box";

    public static final int WEAPON_SPRAY = 0;    // Vulcan
    public static final int WEAPON_STRAIGHT = 1; // Laser
    public static final int WEAPON_PLASMA = 2;   // Plasma
    private int weapon = WEAPON_SPRAY;

    private final int[] weaponLevels = new int[]{ 1, 1, 1 };

    private int missilePickupCount = 0;
    private int missileLevel = 0;
    private boolean homingMissileMode = true;

    // PowerUp stack (maksimal 5), level masing-masing ability (1..3), dan instance ability aktif (maksimal 1 aktif)
    private final Deque<PowerUpAbility> powerUpQueue = new ArrayDeque<>();
    private final EnumMap<PowerUpAbility, Integer> abilityLevels = new EnumMap<>(PowerUpAbility.class);

    private Shield activeShield;
    private SlowMotion activeSlowMotion;
    private WingmanSupport activeWingman;
    private boolean pendingInitialBulletConvert = false;
    private float boostTimer = 0f;

    private final Deque<AfterimageNode> slowMoTrail = new ArrayDeque<>(MAX_AFTERIMAGES);
    private float afterimageSampleTimer = 0f;

    private final ShootingPattern[][] patterns = buildPatterns();

    private static ShootingPattern[][] buildPatterns() {
        ShootingPattern[][] result = new ShootingPattern[3][MAX_LEVEL];
        for (int level = 1; level <= MAX_LEVEL; level++) {
            float spread = MAX_SPREAD_DEG * (level - 1) / (MAX_LEVEL - 1);
            result[WEAPON_SPRAY][level - 1] =
                new SpreadShot(BULLET_SPEED, 2 * level - 1, spread, BULLET_DAMAGE * 2, 0f, null, null, "bullet_vulcan");

            result[WEAPON_STRAIGHT][level - 1] =
                new SpreadShot(STRAIGHT_SPEED, level, 0f, BULLET_DAMAGE * 3,
                    STRAIGHT_SPACING, null, null, STRAIGHT_SPRITE);

            int plasmaDamage = BULLET_DAMAGE + (level - 1) / 8;
            result[WEAPON_PLASMA][level - 1] =
                new FrontShot(1220f + (level - 1) * 15f, plasmaDamage / 2, PLASMA_SPRITE);
        }
        return result;
    }

    public Player(int hp, int power, float speed, SpriteBatch batch, Texture texture,
                  Texture bulletTexture, List<SpecialWeapon> specialWeapons) {
        super(280, 50,
            texture != null ? texture.getWidth() : 22,
            texture != null ? texture.getHeight() : 28,
            speed, batch, texture);
        this.spawnX = 280;
        this.spawnY = 50;
        this.maxHp = MAX_PLAYER_HP;
        this.hp = Math.max(1, Math.min(MAX_PLAYER_HP, hp > 0 ? hp : MAX_PLAYER_HP));
        this.power = clampLevel(power);
        this.weaponLevels[WEAPON_SPRAY] = this.power;
        this.speed = speed;
        this.batch = batch;
        this.texture = texture;
        this.bulletTexture = bulletTexture;
        resetAbilityLevels();
        setSpecialWeapons(specialWeapons);
    }

    public Player(float x, float y, String name, int hp, int power, int spellCards) {
        super(x, y, 22, 28, 220f, null, null);
        this.spawnX = x;
        this.spawnY = y;
        this.name = (name != null) ? name : "Vanguard";
        this.maxHp = MAX_PLAYER_HP;
        this.hp = Math.max(1, Math.min(MAX_PLAYER_HP, hp > 0 ? hp : MAX_PLAYER_HP));
        this.power = clampLevel(power > 0 ? power : 1);
        this.weaponLevels[WEAPON_SPRAY] = this.power;
        this.spellCards = Math.max(0, spellCards);
        this.speed = 350f;
        resetAbilityLevels();
        setSpecialWeapons(List.of(new BombWeapon(), new MissileWeapon()));
    }

    private void resetAbilityLevels() {
        for (PowerUpAbility ability : PowerUpAbility.values()) {
            abilityLevels.put(ability, 1);
        }
    }

    private float getEffectiveWidth() {
        if (texture != null) return texture.getWidth();
        if (spriteRegion != null) return spriteRegion.getRegionWidth();
        return width;
    }

    private float getEffectiveHeight() {
        if (texture != null) return texture.getHeight();
        if (spriteRegion != null) return spriteRegion.getRegionHeight();
        return height;
    }

    @Override
    public Polygon getCoreHitbox() {
        return getCoreHitBox();
    }

    public Polygon getCoreHitBox() {
        float w = getEffectiveWidth();
        float h = getEffectiveHeight();
        float centerX = this.x + w / 2f;
        float centerY = this.y + h / 2f;

        float[] vertices = {
            centerX, centerY + h / 4,
            centerX - w / 4, centerY - h / 4,
            centerX + w / 4, centerY - h / 4
        };

        return new Polygon(vertices);
    }

    public Polygon getGrazeHitbox() {
        float w = getEffectiveWidth() * 1.8f;
        float h = getEffectiveHeight() * 1.8f;
        float halfW = w / 2f;
        float halfH = h / 2f;
        float cx = this.x + getEffectiveWidth() / 2f;
        float cy = this.y + getEffectiveHeight() / 2f;
        float[] vertices = {
            cx - halfW, cy - halfH,
            cx + halfW, cy - halfH,
            cx + halfW, cy + halfH,
            cx - halfW, cy + halfH
        };
        return new Polygon(vertices);
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (invulnerableTimer > 0f) {
            invulnerableTimer = Math.max(0f, invulnerableTimer - delta);
        }

        if (activeShield != null) {
            activeShield.update(delta);
            if (activeShield.isFinished()) {
                activeShield = null;
            }
        }

        if (activeSlowMotion != null) {
            activeSlowMotion.update(delta);
            if (activeSlowMotion.isFinished()) {
                activeSlowMotion = null;
                slowMoTrail.clear();
                afterimageSampleTimer = 0f;
            } else {
                updateSlowMoAfterimages(delta);
            }
        } else if (!slowMoTrail.isEmpty()) {
            slowMoTrail.clear();
            afterimageSampleTimer = 0f;
        }

        if (boostTimer > 0f) {
            boostTimer = Math.max(0f, boostTimer - delta);
        }
    }

    public void updateActiveAbilities(float delta, List<GameObject> entities) {
        if (activeWingman != null) {
            activeWingman.update(delta, entities);
            if (activeWingman.isFinished()) {
                activeWingman = null;
            }
        }

        Iterator<SpecialAttack> iter = activeAbilityAttacks.iterator();
        while (iter.hasNext()) {
            SpecialAttack attack = iter.next();
            attack.update(delta);
            attack.checkHits(entities, this);
            if (attack.isFinished()) {
                iter.remove();
            }
        }
    }

    public void clearActiveAbilityAttacks() {
        activeAbilityAttacks.clear();
    }

    private void updateSlowMoAfterimages(float delta) {
        if (slowMoTrail.isEmpty()) {
            slowMoTrail.addLast(new AfterimageNode(this.x, this.y));
            afterimageSampleTimer = 0f;
            return;
        }

        afterimageSampleTimer += delta;
        if (afterimageSampleTimer >= AFTERIMAGE_SAMPLE_INTERVAL) {
            afterimageSampleTimer = 0f;
            if (slowMoTrail.size() >= MAX_AFTERIMAGES) {
                slowMoTrail.removeFirst();
            }
            slowMoTrail.addLast(new AfterimageNode(this.x, this.y));
        }
    }

    public void input() {
        if (Gdx.graphics == null) return;
        float delta = Gdx.graphics.getDeltaTime();
        focused = Gdx.input != null && Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
        float baseMoveSpeed = isBoostActive() ? speed * 1.25f : speed;
        float moveSpeed = focused ? baseMoveSpeed * 0.45f : baseMoveSpeed;
        if (Gdx.input != null) {
            if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
                this.y += moveSpeed * delta;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
                this.y -= moveSpeed * delta;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
                this.x -= moveSpeed * delta;
            }
            if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
                this.x += moveSpeed * delta;
            }
        }

        float minX = 20;
        float maxX = Gdx.graphics.getWidth() - 20 - getEffectiveWidth();
        float minY = 20;
        float maxY = Gdx.graphics.getHeight() - 20 - getEffectiveHeight();

        this.x = Math.max(minX, Math.min(maxX, this.x));
        this.y = Math.max(minY, Math.min(maxY, this.y));
    }

    /** True jika salah satu dari 5 ability sedang aktif di layar. */
    public boolean hasAnyAbilityActive() {
        boolean shieldOn = activeShield != null && !activeShield.isFinished();
        boolean slowOn = activeSlowMotion != null && !activeSlowMotion.isFinished();
        boolean wingmanOn = activeWingman != null && !activeWingman.isFinished();
        boolean specialAttackOn = !activeAbilityAttacks.isEmpty();
        return shieldOn || slowOn || wingmanOn || specialAttackOn;
    }

    /** Mengaktifkan ability berikutnya HANYA jika belum ada ability lain yang sedang aktif. */
    public boolean tryActivateNextPowerUp(float playfieldWidth, float playfieldHeight) {
        if (Gdx.input == null || !Gdx.input.isKeyJustPressed(Input.Keys.SHIFT_LEFT)) {
            return false;
        }
        if (hasAnyAbilityActive() || powerUpQueue.isEmpty()) {
            return false;
        }
        PowerUpAbility ability = powerUpQueue.pollFirst();
        if (ability == null) return false;

        int lvl = getAbilityLevel(ability);
        float originX = this.x + (getEffectiveWidth() / 2f);
        float originY = this.y + getEffectiveHeight();

        switch (ability) {
            case SHIELD -> {
                this.activeShield = new Shield(this, lvl);
                this.pendingInitialBulletConvert = true;
            }
            case SLOW_MOTION -> {
                this.activeSlowMotion = new SlowMotion(this, lvl);
                this.slowMoTrail.clear();
                this.slowMoTrail.addLast(new AfterimageNode(this.x, this.y));
                this.afterimageSampleTimer = 0f;
                this.pendingInitialBulletConvert = true;
            }
            case WINGMAN_SUPPORT -> this.activeWingman = new WingmanSupport(this, playfieldWidth, playfieldHeight, lvl);
            case ROCKET -> {
                BombWeapon rocketWeapon = findBomb();
                if (rocketWeapon == null) rocketWeapon = new BombWeapon();
                rocketWeapon.setLevel(lvl);
                SpecialAttack rocketAttack = rocketWeapon.fire(originX, originY, this.power);
                if (rocketAttack != null) {
                    activeAbilityAttacks.add(rocketAttack);
                    AudioManager.getInstance().playSound(AudioManager.SFX_PLAYER_SPECIAL);
                }
            }
            case MISSILE -> {
                MissileWeapon missileWeapon = findMissile();
                if (missileWeapon == null) missileWeapon = new MissileWeapon();
                missileWeapon.setLevel(lvl);
                SpecialAttack missileAttack = missileWeapon.fire(originX, originY, this.power);
                if (missileAttack != null) {
                    activeAbilityAttacks.add(missileAttack);
                    AudioManager.getInstance().playSound(AudioManager.SFX_PLAYER_SPECIAL);
                }
            }
        }
        return true;
    }

    public void activateBoost(float durationSeconds) {
        this.boostTimer = Math.max(this.boostTimer, durationSeconds);
    }

    public boolean hasActiveShield() {
        return activeShield != null && !activeShield.isFinished();
    }

    public Shield getActiveShield() {
        return hasActiveShield() ? activeShield : null;
    }

    public boolean isSlowMotionActive() {
        return activeSlowMotion != null && !activeSlowMotion.isFinished();
    }

    public SlowMotion getActiveSlowMotion() {
        return isSlowMotionActive() ? activeSlowMotion : null;
    }

    public boolean hasActiveWingman() {
        return activeWingman != null && !activeWingman.isFinished();
    }

    public WingmanSupport getActiveWingman() {
        return hasActiveWingman() ? activeWingman : null;
    }

    public boolean isBoostActive() {
        return boostTimer > 0f;
    }

    /** Mengembalikan true satu kali tepat saat Shield atau Slow Motion baru diaktifkan. */
    public boolean consumeInitialBulletConversion() {
        if (!pendingInitialBulletConvert) return false;
        pendingInitialBulletConvert = false;
        return true;
    }

    public boolean canPickPowerUp() {
        return powerUpQueue.size() < MAX_POWERUP_STACK;
    }

    public int getAbilityLevel(PowerUpAbility ability) {
        return abilityLevels.getOrDefault(ability, 1);
    }

    public void setAbilityLevel(PowerUpAbility ability, int level) {
        if (ability == null) return;
        int clamped = MathUtils.clamp(level, 1, MAX_ABILITY_LEVEL);
        abilityLevels.put(ability, clamped);
        if (ability == PowerUpAbility.ROCKET) {
            BombWeapon b = findBomb();
            if (b != null) b.setLevel(clamped);
        } else if (ability == PowerUpAbility.MISSILE) {
            MissileWeapon m = findMissile();
            if (m != null) m.setLevel(clamped);
        }
    }

    public void upgradeAbilityLevel(PowerUpAbility ability) {
        if (ability != null) {
            setAbilityLevel(ability, getAbilityLevel(ability) + 1);
        }
    }

    // ---- Level special weapon (dinaikkan lewat sesi belanja) ----

    private BombWeapon findBomb() {
        for (SpecialWeapon w : specialWeapons) if (w instanceof BombWeapon b) return b;
        return null;
    }

    private MissileWeapon findMissile() {
        for (SpecialWeapon w : specialWeapons) if (w instanceof MissileWeapon m) return m;
        return null;
    }

    public int getSpecialLevel(SpecialUpgrade which) {
        return switch (which) {
            case BOMB -> { BombWeapon b = findBomb(); yield b != null ? b.getLevel() : 1; }
            case MISSILE -> { MissileWeapon m = findMissile(); yield m != null ? m.getLevel() : 1; }
            case SHIELD -> getAbilityLevel(PowerUpAbility.SHIELD);
            case SLOW_MOTION -> getAbilityLevel(PowerUpAbility.SLOW_MOTION);
            case WINGMAN -> getAbilityLevel(PowerUpAbility.WINGMAN_SUPPORT);
        };
    }

    public void setSpecialLevel(SpecialUpgrade which, int level) {
        int lvl = MathUtils.clamp(level, 1, SpecialUpgrade.MAX_LEVEL);
        switch (which) {
            case BOMB -> { BombWeapon b = findBomb(); if (b != null) b.setLevel(lvl); }
            case MISSILE -> { MissileWeapon m = findMissile(); if (m != null) m.setLevel(lvl); }
            case SHIELD -> setAbilityLevel(PowerUpAbility.SHIELD, lvl);
            case SLOW_MOTION -> setAbilityLevel(PowerUpAbility.SLOW_MOTION, lvl);
            case WINGMAN -> setAbilityLevel(PowerUpAbility.WINGMAN_SUPPORT, lvl);
        }
    }

    public boolean isSpecialMaxed(SpecialUpgrade which) {
        return getSpecialLevel(which) >= SpecialUpgrade.MAX_LEVEL;
    }

    /** Menaikkan satu level; false jika sudah level maksimal (3). */
    public boolean upgradeSpecial(SpecialUpgrade which) {
        if (which == null || isSpecialMaxed(which)) return false;
        setSpecialLevel(which, getSpecialLevel(which) + 1);
        return true;
    }

    /** True jika masih ada special weapon yang belum level maksimal. */
    public boolean hasUpgradableSpecial() {
        for (SpecialUpgrade u : SpecialUpgrade.values()) if (!isSpecialMaxed(u)) return true;
        return false;
    }

    public List<PowerUpAbility> getQueuedPowerUps() {
        return Collections.unmodifiableList(new ArrayList<>(powerUpQueue));
    }

    @Override
    public void shootBullet(BulletManager bulletManager) {
        if (Gdx.graphics == null || Gdx.input == null || bulletManager == null) return;
        float delta = Gdx.graphics.getDeltaTime();
        lastBullet += delta;
        lastPlasmaSound += delta;
        lastMissile += delta;

        if (Gdx.input.isKeyPressed(Input.Keys.Z)) {
            float originX = this.x + getEffectiveWidth() / 2f;
            float originY = this.y + getEffectiveHeight();
            float fireRateMultiplier = isBoostActive() ? 0.62f : 1.0f;

            if (weapon == WEAPON_PLASMA) {
                int activeLvl = weaponLevels[WEAPON_PLASMA];
                float levelInterval = Math.max(0.010f, PLASMA_FIRE_INTERVAL - (activeLvl - 1) * 0.0005f);
                float effectivePlasmaInterval = levelInterval * fireRateMultiplier;

                if (lastBullet >= effectivePlasmaInterval) {
                    lastBullet = 0f;
                    firePlasmaScaled(originX, originY, activeLvl, bulletManager);

                    if (lastPlasmaSound >= FIRE_INTERVAL * fireRateMultiplier) {
                        lastPlasmaSound = 0f;
                        AudioManager.getInstance().playSound(AudioManager.SFX_PLAYER_SHOOT);
                    }
                }
            } else if (lastBullet >= FIRE_INTERVAL * fireRateMultiplier) {
                lastBullet = 0f;
                int activeLvl = weaponLevels[weapon];
                patterns[weapon][activeLvl - 1].execute(originX, originY, bulletManager, true);
                AudioManager.getInstance().playSound(AudioManager.SFX_PLAYER_SHOOT);
            }

            float effectiveMissileInterval = MISSILE_INTERVAL * fireRateMultiplier;
            if (missileLevel > 0 && lastMissile >= effectiveMissileInterval) {
                lastMissile = 0f;
                int missileDamage = (2 + missileLevel) * BULLET_DAMAGE / 4;
                float missileSpeed = 290f + missileLevel * 25f;
                float missileOriginY = this.y + getEffectiveHeight() * 0.5f;

                if (isBoostActive()) {
                    String animKey = "missile" + missileLevel;
                    BulletMovementPattern missileStrategy = homingMissileMode
                        ? new HomingBulletMovement(bulletManager.getEntities(), missileSpeed, 260f, 3.0f)
                        : new FantasySealMovement(bulletManager.getEntities(), 0.22f, missileSpeed * 1.15f, 320f);

                    int beforeCount = bulletManager.getActivePlayerBullets().size();
                    VFormationShot boostVShot = new VFormationShot(
                        missileSpeed,
                        missileDamage,
                        14f,
                        14f,
                        null,
                        animKey
                    ).withBulletMovement(missileStrategy);
                    boostVShot.execute(originX, missileOriginY, bulletManager, true);

                    Animation<TextureRegion> missileAnim = AssetManager.getInstance().getAnimation(animKey);
                    if (missileAnim != null) {
                        List<Bullet> activeBullets = bulletManager.getActivePlayerBullets();
                        for (int i = beforeCount; i < activeBullets.size(); i++) {
                            activeBullets.get(i).setAnimation(missileAnim);
                        }
                    }
                } else {
                    VMissileShot vShot = new VMissileShot(
                        homingMissileMode,
                        missileLevel,
                        missileDamage,
                        missileSpeed,
                        bulletManager.getEntities()
                    );
                    vShot.execute(originX, missileOriginY, bulletManager, true);
                }
            }
        }
    }

    private void firePlasmaScaled(float originX, float originY, int activeLvl, BulletManager bulletManager) {
        float beamWidth = 7f + (activeLvl - 1) * 1.8f;
        float plasmaSpeed = 660f + (activeLvl - 1) * 18f;
        int segmentDamage = BULLET_DAMAGE / 4 + (activeLvl - 1) / 4;
        float turnRate = 3.2f + (activeLvl - 1) * 0.25f;

        float[] xOffsets;
        if (activeLvl >= 8) {
            xOffsets = new float[]{ -16f, 0f, 16f };
        } else if (activeLvl >= 5) {
            xOffsets = new float[]{ -10f, 10f };
        } else {
            xOffsets = new float[]{ 0f };
        }

        for (float offset : xOffsets) {
            FrontShot plasmaShot = new FrontShot(plasmaSpeed, segmentDamage, PLASMA_SPRITE)
                .withBulletMovement(new HomingBulletMovement(bulletManager.getEntities(), plasmaSpeed, 380f, turnRate));
            plasmaShot.execute(originX + offset - (beamWidth / 2f), originY - 6f, bulletManager, true);

            List<Bullet> activeBullets = bulletManager.getActivePlayerBullets();
            if (!activeBullets.isEmpty()) {
                Bullet fired = activeBullets.get(activeBullets.size() - 1);
                fired.setWidth(beamWidth);
                fired.setHeight(16f);
            }
        }
    }

    public SpecialAttack shootSpecial() {
        if (Gdx.graphics == null || Gdx.input == null) return null;
        lastSpecial += Gdx.graphics.getDeltaTime();
        if (specialWeapons.isEmpty()) return null;

        SpecialWeapon special = specialWeapons.get(specialIndex);
        if (Gdx.input.isKeyJustPressed(Input.Keys.X)
            && lastSpecial >= special.getCooldown() && spellCards > 0) {
            lastSpecial = 0f;
            spellCards--;
            notifyObservers();
            SpecialAttack attack = special.fire(
                this.x + (getEffectiveWidth() / 2f),
                this.y + getEffectiveHeight(),
                this.power);
            AudioManager.getInstance().playSound(AudioManager.SFX_PLAYER_SPECIAL);
            return attack;
        }
        return null;
    }

    public void setSpecialWeapons(List<SpecialWeapon> weapons) {
        specialWeapons.clear();
        if (weapons != null) specialWeapons.addAll(weapons);
        specialIndex = 0;
    }

    public void switchSpecial() {
        if (!specialWeapons.isEmpty()) specialIndex = (specialIndex + 1) % specialWeapons.size();
    }

    public SpecialWeapon getCurrentSpecial() {
        return specialWeapons.isEmpty() ? null : specialWeapons.get(specialIndex);
    }

    private String getCurrentWeaponSpriteKey() {
        return switch (this.weapon) {
            case WEAPON_STRAIGHT -> "player_laser";
            case WEAPON_PLASMA -> "player_plasma";
            default -> "player_vulcan";
        };
    }

    @Override
    public void render() {
        render(this.batch);
    }

    @Override
    public void render(SpriteBatch targetBatch) {
        if (targetBatch == null || !active) return;

        // 1. Gambar 3 bayangan (Afterimage Trail) saat Slow Motion aktif
        if (isSlowMotionActive() && !slowMoTrail.isEmpty()) {
            renderSlowMoAfterimages(targetBatch);
        }

        // 2. Gambar pesawat utama sesuai status senjata (Vulcan / Laser / Plasma)
        TextureRegion currentRegion = AssetManager.getInstance().getTextureRegion(getCurrentWeaponSpriteKey());
        if (currentRegion != null) {
            targetBatch.draw(currentRegion, this.x, this.y);
        } else if (texture != null) {
            targetBatch.draw(texture, this.x, this.y);
        } else {
            super.render(targetBatch);
        }

        // 3. Gambar Shield jika aktif
        if (hasActiveShield()) {
            activeShield.render(targetBatch);
        }
    }

    public void renderActiveAbilities(SpriteBatch targetBatch) {
        if (hasActiveWingman()) {
            activeWingman.render(targetBatch);
        }
        for (SpecialAttack attack : activeAbilityAttacks) {
            attack.render(targetBatch);
        }
    }

    private void renderSlowMoAfterimages(SpriteBatch targetBatch) {
        TextureRegion ghostRegion = AssetManager.getInstance().getTextureRegion(getCurrentWeaponSpriteKey());
        if (ghostRegion == null) {
            ghostRegion = this.spriteRegion;
        }
        if (ghostRegion == null && this.texture != null) {
            ghostRegion = new TextureRegion(this.texture);
        }
        if (ghostRegion == null) return;

        float prevColor = targetBatch.getPackedColor();
        int count = slowMoTrail.size();
        int index = 0;

        for (AfterimageNode node : slowMoTrail) {
            int alphaSlot = Math.max(0, Math.min(AFTERIMAGE_ALPHAS.length - 1,
                (AFTERIMAGE_ALPHAS.length - count) + index));
            float alpha = AFTERIMAGE_ALPHAS[alphaSlot];

            targetBatch.setColor(1f, 1f, 1f, alpha);
            targetBatch.draw(ghostRegion, node.x, node.y);
            index++;
        }

        targetBatch.setPackedColor(prevColor);
    }

    public void renderFocusIndicator(ShapeRenderer shapeRenderer) {
        if (shapeRenderer == null || isDestroyed()) return;
        float cx = this.x + getEffectiveWidth() / 2f;
        float cy = this.y + getEffectiveHeight() / 2f;

        if (focused) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.circle(cx, cy, 4f);
            shapeRenderer.end();
        }
    }

    public void switchWeapon() {
        setWeapon((weapon + 1) % 3);
    }

    public void setWeapon(int newWeapon) {
        if (newWeapon < 0 || newWeapon > 2) return;
        this.weapon = newWeapon;
        this.power = weaponLevels[this.weapon];

        String playerSpriteKey = switch (this.weapon) {
            case WEAPON_STRAIGHT -> "player_laser";
            case WEAPON_PLASMA -> "player_plasma";
            default -> "player_vulcan";
        };
        TextureRegion reg = AssetManager.getInstance().getTextureRegion(playerSpriteKey);
        if (reg != null) {
            setSprite(reg);
            if (this.texture != null) {
                this.texture = reg.getTexture();
            }
        }
        notifyObservers();
    }

    public int getWeapon() {
        return weapon;
    }

    public void takeDamage(int damage) {
        if (invulnerableTimer > 0f || hasActiveShield()) return;
        this.hp -= damage;
        if (this.hp <= 0) {
            if (this.lives > 1) {
                this.lives--;
                this.maxHp = MAX_PLAYER_HP;
                this.hp = MAX_PLAYER_HP;
                this.x = spawnX;
                this.y = spawnY;
                this.invulnerableTimer = 2.5f;
                this.slowMoTrail.clear();
            } else {
                this.lives = 0;
                this.hp = 0;
                destroy();
            }
            AudioManager.getInstance().playSound(AudioManager.SFX_PLAYER_DESTROY);
        }
        notifyObservers();
    }

    public void takeDamage(int damage, BulletManager bulletManager, List<GameObject> entities) {
        if (invulnerableTimer > 0f || hasActiveShield()) return;
        takeDamage(damage);
        if (bulletManager != null && this.hp == 0) {
            bulletManager.clearEnemyBullets(entities);
        }
    }

    public void collectItem(Item item) {
        if (item == null || item.isDestroyed()) return;

        switch (item.getItemType()) {
            case BULLET_VULCAN, SHOTPATT -> upgradeAndEquipWeapon(WEAPON_SPRAY);
            case BULLET_LASER -> upgradeAndEquipWeapon(WEAPON_STRAIGHT);
            case BULLET_PLASMA -> upgradeAndEquipWeapon(WEAPON_PLASMA);

            case MISSILE_HOMING, MISSILE -> {
                this.homingMissileMode = true;
                registerMissilePickup();
            }
            case MISSILE_SEAL -> {
                this.homingMissileMode = false;
                registerMissilePickup();
            }

            case POWERUP, POWERUPS -> {
                if (!canPickPowerUp()) {
                    return; // Kuota ability (5) penuh -> item tidak diambil dan terus turun
                }
                PowerUpAbility[] abilities = PowerUpAbility.values();
                PowerUpAbility picked = abilities[MathUtils.random(abilities.length - 1)];
                powerUpQueue.addLast(picked);
            }

            case BOOST -> activateBoost(BOOST_DURATION);

            case POINTS -> addScore(500L);

            case FAIRY -> {
                this.lives++;
                this.hp = MAX_PLAYER_HP;
                notifyObservers();
            }
        }

        addScore(100L);
        item.markCollected();
        AudioManager.getInstance().playSound("pick");
    }

    private void upgradeAndEquipWeapon(int targetWeapon) {
        weaponLevels[targetWeapon] = clampLevel(weaponLevels[targetWeapon] + 1);
        setWeapon(targetWeapon);
    }

    private void registerMissilePickup() {
        missilePickupCount++;
        if (missilePickupCount >= 10) {
            missileLevel = 4;
        } else if (missilePickupCount >= 6) {
            missileLevel = 3;
        } else if (missilePickupCount >= 3) {
            missileLevel = 2;
        } else if (missilePickupCount >= 1) {
            missileLevel = 1;
        }
    }

    public void addGraze() {
        this.grazeCount++;
        addScore(50L);
        notifyObservers();
    }

    public boolean isInvulnerable() { return invulnerableTimer > 0f; }
    public boolean isGameOver() { return lives <= 0 || isDestroyed(); }

    public void resetGame() {
        this.x = spawnX;
        this.y = spawnY;
        this.maxHp = MAX_PLAYER_HP;
        this.hp = MAX_PLAYER_HP;
        this.lives = 3;
        this.spellCards = 3;
        this.lastSpecial = 10f;
        this.specialIndex = 0;
        this.weaponLevels[0] = 1;
        this.weaponLevels[1] = 1;
        this.weaponLevels[2] = 1;
        this.missilePickupCount = 0;
        this.missileLevel = 0;
        this.powerUpQueue.clear();
        resetAbilityLevels();
        for (SpecialUpgrade u : new SpecialUpgrade[] {SpecialUpgrade.BOMB, SpecialUpgrade.MISSILE}) setSpecialLevel(u, 1);
        this.activeShield = null;
        this.activeSlowMotion = null;
        this.activeWingman = null;
        this.activeAbilityAttacks.clear();
        this.slowMoTrail.clear();
        this.afterimageSampleTimer = 0f;
        this.boostTimer = 0f;
        setWeapon(WEAPON_SPRAY);
        this.score = 0;
        this.grazeCount = 0;
        this.invulnerableTimer = 0f;
        this.active = true;
        this.pendingInitialBulletConvert = false;
        notifyObservers();
    }

    public void registerObserver(GameObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
            notifyObservers();
        }
    }

    private void notifyObservers() {
        for (GameObserver observer : observers) {
            observer.onScoreChanged(score);
            observer.onHpChanged(hp);
            observer.onSpellCardsChanged(spellCards);
            observer.onPowerChanged(power);
            observer.onGrazeChanged(grazeCount);
            observer.onLivesChanged(lives);
        }
    }

    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getLives() { return lives; }
    public int getSpellCards() { return spellCards; }
    public int getGrazeCount() { return grazeCount; }
    public int getPower() { return power; }
    public int getPowerUpCount() { return powerUpQueue.size(); }
    public int getMissileLevel() { return missileLevel; }

    public void setPower(int power) {
        int clamped = clampLevel(power);
        this.weaponLevels[this.weapon] = clamped;
        this.power = clamped;
        notifyObservers();
    }

    private static int clampLevel(int p) { return Math.max(1, Math.min(MAX_LEVEL, p)); }
    public float getSpeed() { return speed; }
    public long getScore() { return score; }
    public void addHp(int hp) {
        this.hp = Math.max(0, Math.min(MAX_PLAYER_HP, this.hp + hp));
        notifyObservers();
    }
    public void addScore(int score) { addScore((long) score); }
    public void addScore(long score) {
        this.score += score;
        notifyObservers();
    }

    // ====================================================
    // Save / Load
    // ====================================================

    public static class State {
        public int hp;
        public int lives;
        public int spellCards;
        public long score;
        public int grazeCount;
        public float x;
        public float y;
        public int weapon;
        public int[] weaponLevels = new int[] { 1, 1, 1 };
        public int missilePickupCount;
        public int missileLevel;
        public boolean homingMissileMode;
        public int specialIndex;
        public float lastSpecial;
        public float invulnerableTimer;
        public float shieldTimer;
        public int shieldLevel = 1;
        public float slowMotionElapsed;
        public int slowMotionLevel = 1;
        public boolean slowMotionActive;
        public float boostTimer;
        public ArrayList<String> powerUps = new ArrayList<>();
        public ArrayList<Integer> abilityLevelValues = new ArrayList<>();
        public int bombLevel = 1;
        public int missileWeaponLevel = 1;

        public State() {
        }
    }

    public State captureState() {
        State st = new State();
        st.hp = hp;
        st.lives = lives;
        st.spellCards = spellCards;
        st.score = score;
        st.grazeCount = grazeCount;
        st.x = x;
        st.y = y;
        st.weapon = weapon;
        st.weaponLevels = weaponLevels.clone();
        st.missilePickupCount = missilePickupCount;
        st.missileLevel = missileLevel;
        st.homingMissileMode = homingMissileMode;
        st.specialIndex = specialIndex;
        st.lastSpecial = lastSpecial;
        st.invulnerableTimer = invulnerableTimer;
        st.shieldTimer = hasActiveShield() ? activeShield.getRemainingTime() : 0f;
        st.shieldLevel = getAbilityLevel(PowerUpAbility.SHIELD);
        st.slowMotionActive = isSlowMotionActive();
        st.slowMotionElapsed = isSlowMotionActive() ? activeSlowMotion.getElapsed() : 0f;
        st.slowMotionLevel = getAbilityLevel(PowerUpAbility.SLOW_MOTION);
        st.boostTimer = boostTimer;
        for (PowerUpAbility ability : powerUpQueue) {
            st.powerUps.add(ability.name());
        }
        for (PowerUpAbility ability : PowerUpAbility.values()) {
            st.abilityLevelValues.add(getAbilityLevel(ability));
        }
        st.bombLevel = getAbilityLevel(PowerUpAbility.ROCKET);
        st.missileWeaponLevel = getAbilityLevel(PowerUpAbility.MISSILE);
        return st;
    }

    public void restoreState(State st) {
        if (st == null) return;
        this.active = true;
        this.maxHp = MAX_PLAYER_HP;
        this.hp = Math.max(1, Math.min(st.hp, MAX_PLAYER_HP));
        this.lives = Math.max(1, st.lives);
        this.spellCards = Math.max(0, st.spellCards);
        this.score = Math.max(0L, st.score);
        this.grazeCount = Math.max(0, st.grazeCount);
        this.x = st.x;
        this.y = st.y;
        if (st.weaponLevels != null) {
            for (int i = 0; i < weaponLevels.length && i < st.weaponLevels.length; i++) {
                weaponLevels[i] = clampLevel(st.weaponLevels[i]);
            }
        }
        this.missilePickupCount = Math.max(0, st.missilePickupCount);
        this.missileLevel = Math.max(0, Math.min(4, st.missileLevel));
        this.homingMissileMode = st.homingMissileMode;
        this.specialIndex = (specialWeapons.isEmpty() || st.specialIndex < 0 || st.specialIndex >= specialWeapons.size())
            ? 0 : st.specialIndex;
        this.lastSpecial = st.lastSpecial;
        this.invulnerableTimer = Math.max(0f, st.invulnerableTimer);
        this.pendingInitialBulletConvert = false;
        this.activeAbilityAttacks.clear();

        resetAbilityLevels();
        if (st.abilityLevelValues != null && !st.abilityLevelValues.isEmpty()) {
            PowerUpAbility[] all = PowerUpAbility.values();
            for (int i = 0; i < all.length && i < st.abilityLevelValues.size(); i++) {
                setAbilityLevel(all[i], st.abilityLevelValues.get(i));
            }
        } else {
            setAbilityLevel(PowerUpAbility.ROCKET, st.bombLevel);
            setAbilityLevel(PowerUpAbility.MISSILE, st.missileWeaponLevel);
        }

        this.activeShield = null;
        if (st.shieldTimer > 0f) {
            this.activeShield = new Shield(this, Math.max(1, st.shieldLevel));
            this.activeShield.restoreRemainingTime(st.shieldTimer);
        }

        this.activeSlowMotion = null;
        this.slowMoTrail.clear();
        this.afterimageSampleTimer = 0f;
        if (st.slowMotionActive) {
            this.activeSlowMotion = new SlowMotion(this, Math.max(1, st.slowMotionLevel));
            this.activeSlowMotion.restoreElapsed(st.slowMotionElapsed);
        }

        this.activeWingman = null;
        this.boostTimer = Math.max(0f, st.boostTimer);
        this.powerUpQueue.clear();
        if (st.powerUps != null) {
            for (String name : st.powerUps) {
                if (powerUpQueue.size() >= MAX_POWERUP_STACK) break;
                try {
                    powerUpQueue.addLast(PowerUpAbility.valueOf(name));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        setWeapon(st.weapon >= 0 && st.weapon <= 2 ? st.weapon : WEAPON_SPRAY);
    }
}
