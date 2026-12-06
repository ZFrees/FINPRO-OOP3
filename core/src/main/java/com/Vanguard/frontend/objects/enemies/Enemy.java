package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.EntityShooter;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.effects.SummonAnimation;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.Vanguard.frontend.systems.AudioManager;
import com.Vanguard.frontend.systems.HitFlashShader;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

public class Enemy extends EntityShooter {
    //hitflash config
    private static final float FLASH_DURATION = 0.15f;  // seconds to fade out
    private static final float FLASH_STRENGTH = 0.6f;   // 1 is fully white
    protected float hitFlash = 0f;

    protected String name;
    protected int hp;
    protected int maxHp;
    protected int power;
    protected long scoreValue = 100;
    protected int collisionCooldown = 1;
    protected long lastcollision = 0;

    //item drop behaviour
    protected ItemType itemDrop = null;
    protected float itemChance = 0f;

    //other params
    protected boolean damageable = true;
    protected boolean collidable = true;

    //summon-in animation (null when not summoning)
    private SummonAnimation summon = null;

    //hitbox
    protected float shotHitboxWidth = 0f;
    protected float shotHitboxHeight = 0f;

    //bullet behvaiour
    protected float shootTimer = 0f;
    protected float shootDelay = 0.3f;
    protected float shootInterval = 1.2f;
    protected int maxShots = 5;
    protected int shotsFired = 0;

    //track
    protected float w = (Gdx.graphics != null) ? Gdx.graphics.getWidth() : 640f;
    protected float h = (Gdx.graphics != null) ? Gdx.graphics.getHeight() : 480f;

    //for burst attacks, default is off
    protected int burstSize = 0;
    protected float burstInterval = 0.2f;
    protected float burstPause = 1.5f;
    protected int burstCount = 0;

//    public Enemy(String name, int maxHp) {
//        super(200, 380, 24, 24, 0, );
//        this.name = name;
//        this.hp = maxHp;
//        this.maxHp = maxHp;
//        this.scoreValue = scoreValue;
//        this.collisionCooldown = collisionCooldown;
//    }

    //konstruktor ringkas (dipakai LevelWaveManager / ObjectFactory)
    public Enemy(float x, float y, String name, int hp) {
        this(x, y, 32f, 32f, null, null, name, hp, 100L);
    }

    public Enemy(float x, float y, String name, int hp, long scoreValue) {
        this(x, y, 32f, 32f, null, null, name, hp, scoreValue);
    }

    //custom patterns
    public Enemy(float x, float y, float width, float height, SpriteBatch batch, Texture texture, String name, int hp, long scoreValue, ShootingPattern shootingPattern, EntityMovementPattern movementPattern) {
        super(x, y, width, height, 0, batch, texture, shootingPattern, movementPattern);
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.scoreValue = scoreValue;
    }

    //preset patterns within respective enemy types
    public Enemy(float x, float y, float width, float height, SpriteBatch batch, Texture texture, String name, int hp, long scoreValue) {
        super(x, y, width, height, 0, batch, texture);
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.scoreValue = scoreValue;
    }

    public boolean canShoot(float delta) {
        shootTimer += delta;

        if (burstSize > 0) return canShootBurst(); //if burst it changes, not both at the same time

        if (shotsFired == 0) {
            if (shootTimer >= shootDelay) {
                shotsFired++;
                shootTimer = 0f;
                return true;
            }
        } else if (shotsFired < maxShots) {
            if (shootTimer >= shootInterval) {
                shotsFired++;
                shootTimer = 0f;
                return true;
            }
        }
        return false;
    }

    private boolean canShootBurst() {
        if (shotsFired >= maxShots) return false;

        float wait;
        if (shotsFired == 0)      wait = shootDelay;
        else if (burstCount == 0) wait = burstPause;
        else                      wait = burstInterval;

        if (shootTimer < wait) return false;

        shootTimer = 0f;
        shotsFired++;
        burstCount++;
        if (burstCount >= burstSize) burstCount = 0;
        return true;
    }

    public void setShootTiming(float shootDelay, float shootInterval, int maxShots) {
        this.shootDelay = shootDelay;
        this.shootInterval = shootInterval;
        this.maxShots = maxShots;
    }

    public void setBurst(int burstSize, float burstInterval, float burstPause) {
        this.burstSize = burstSize;
        this.burstInterval = burstInterval;
        this.burstPause = burstPause;
        this.burstCount = 0;
        this.shotsFired = 0;
        this.shootTimer = 0f;
        if (burstSize > 0) this.maxShots = Integer.MAX_VALUE;   // otherwise it stops after 2 shots
    }

    //setter
    public void setHp(int hp) {
        this.hp = Math.max(0, hp);
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setScoreValue(long scoreValue) {
        this.scoreValue = scoreValue;
    }

    //getter
    public int getHp() {
        return this.hp;
    }

    public String getName() {
        return this.name;
    }

    public int getMaxHp() {
        return this.maxHp;
    }

    public long getScoreValue() {
        return this.scoreValue;
    }

    public int getCollisionCooldown() {
        return this.collisionCooldown;
    }

    public int getDamage() { return this.power; }
    public void setPower(int power) { this.power = power; }

    public int getShotsFired() { return shotsFired; }
    public float getShootTimer() { return shootTimer; }
    public float getShootDelay() { return shootDelay; }
    public float getShootInterval() { return shootInterval; }
    public int getMaxShots() { return maxShots; }

    public void startSummon(SummonAnimation animation) {
        this.summon = animation;
        faceInitialHeading();
        animation.start(x + width / 2f, y + height / 2f, Math.max(width, height));
        setAlpha(animation.getEnemyAlpha());
        setScale(animation.getEnemyScale());
    }

    public boolean isSummoning() {
        return summon != null;
    }

    @Override
    public void update(float delta) {
        if (summon != null) {
            summon.update(delta);
            stateTime += delta;
            if (!summon.isFinished()) {
                setAlpha(summon.getEnemyAlpha());
                setScale(summon.getEnemyScale());
                return;                       // frozen until the summon completes
            }
            summon = null;
            setAlpha(1f);
            setScale(1f);
        }
        super.update(delta);
        if (hitFlash > 0f) hitFlash = Math.max(0f, hitFlash - delta);
    }

    @Override
    public void render(SpriteBatch target) {
        if (target == null) return;
        if (summon != null) summon.renderBack(target);

        ShaderProgram shader = (hitFlash > 0f) ? HitFlashShader.get() : null;
        if (shader == null) {
            super.render(target);
        } else {
            target.setShader(shader);
            shader.setUniformf("u_flash", (hitFlash / FLASH_DURATION) * FLASH_STRENGTH);
            super.render(target);
            target.setShader(null);
        }

        if (summon != null) summon.renderFront(target);
    }

    /**
     * Turns the sprite toward its first movement direction, so it does not appear upright and
     * then snap around the moment it starts moving. Takes a 1 ms trial step and undoes the move.
     */
    private void faceInitialHeading() {
        if (!rotateToHeading || movementPattern == null) return;
        float ox = x, oy = y;
        movementPattern.move(this, 0.001f);
        float dx = x - ox, dy = y - oy;
        x = ox;
        y = oy;
        if (dx != 0f || dy != 0f) {
            rotation = (float) Math.toDegrees(Math.atan2(dy, dx)) - spriteFacing;
        }
    }

    public boolean takeDamage(int damage) {
        if (!damageable || summon != null) {
            return false;
        }

        hitFlash = FLASH_DURATION;

        boolean wasAlive = isAlive();
        this.hp -= damage;
        if (this.hp < 0) {
            this.hp = 0;
        }
        if (wasAlive && this.hp == 0) { //dead
            destroy();
            AudioManager.getInstance().playSound(AudioManager.SFX_ENEMY_DESTROY);
            return true;
        }
        return false;
    }

    public boolean isAlive() {
        return (this.hp > 0);
    }

    public boolean handleCCD() {
        if (this.collisionCooldown != 0) {
            long record = System.currentTimeMillis();
            if ((record - lastcollision) >= collisionCooldown* 1000L) {
                lastcollision = record;
                return true;
            }
        }
        return false;
    }

    public ItemType getItemDrop() { return itemDrop; }
    public void setItemDrop(ItemType itemDrop) { this.itemDrop = itemDrop; }

    public boolean isDamageable() { return damageable; }
    public void setDamageable(boolean damageable) { this.damageable = damageable; }

    public boolean isCollidable() { return collidable; }
    public void setCollidable(boolean collidable) { this.collidable = collidable; }

    public void setShotHitboxSize(float width, float height) {
        this.shotHitboxWidth = width;
        this.shotHitboxHeight = height;
    }

    /** Hitbox yang diperiksa terhadap peluru (milik Jaysen). */
    public Polygon getShotHitbox() {
        if (this.shotHitbox != null) {
            this.shotHitbox.setPosition(this.x, this.y);
            return this.shotHitbox;
        }
        float halfW = (shotHitboxWidth > 0f ? shotHitboxWidth : width) / 2f;
        float halfH = (shotHitboxHeight > 0f ? shotHitboxHeight : height) / 2f;
        float[] vertices = new float[] {
            -halfW, -halfH,
            halfW, -halfH,
            halfW, halfH,
            -halfW, halfH
        };
        Polygon hitbox = new Polygon(vertices);
        hitbox.setPosition(this.x + width / 2f, this.y + height / 2f);
        return hitbox;
    }

    /** Kompatibilitas dengan kode Jaysen: mengatur jeda antar tembakan (detik). */
    public void setShootCooldown(float shootCooldown) {
        this.shootInterval = Math.max(0.05f, shootCooldown);
    }

    // ---- Save / Load ----
    public int getBurstCount() { return burstCount; }

    /** Memulihkan kondisi tembakan & HP musuh dari save (tanpa animasi summon). */
    public void restoreCombatState(int hp, float shootTimer, int shotsFired, int burstCount) {
        this.hp = Math.max(1, Math.min(hp, maxHp));
        this.shootTimer = Math.max(0f, shootTimer);
        this.shotsFired = Math.max(0, Math.min(shotsFired, maxShots));
        this.burstCount = Math.max(0, burstCount);
    }
}
