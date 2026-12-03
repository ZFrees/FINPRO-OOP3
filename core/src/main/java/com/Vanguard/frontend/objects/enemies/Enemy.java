
package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.EntityShooter;
import com.Vanguard.frontend.objects.effects.SummonAnimation;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Enemy extends EntityShooter {

    protected String name;
    protected int hp;
    protected int maxHp;
    protected int power;
    protected long scoreValue = 100;
    protected int collisionCooldown = 1;
    protected long lastcollision = 0;

    // Item drop behaviour
    protected ItemType itemDrop = null;
    protected float itemChance = 0f;

    // Other parameters
    protected boolean damageable = true;
    protected boolean collidable = true;

    // Summon animation
    private SummonAnimation summon = null;

    // Hitbox
    protected float shotHitboxWidth = 0f;
    protected float shotHitboxHeight = 0f;

    // Bullet behaviour
    protected float shootTimer = 0f;
    protected float shootDelay = 0.3f;
    protected float shootInterval = 1.2f;
    protected int maxShots = 5;
    protected int shotsFired = 0;

    // Track
    protected float w = Gdx.graphics.getWidth();
    protected float h = Gdx.graphics.getHeight();

    // Custom patterns
    public Enemy(
        float x,
        float y,
        float width,
        float height,
        SpriteBatch batch,
        Texture texture,
        String name,
        int hp,
        long scoreValue,
        ShootingPattern shootingPattern,
        EntityMovementPattern movementPattern
    ) {
        super(
            x,
            y,
            width,
            height,
            0,
            batch,
            texture,
            shootingPattern,
            movementPattern
        );

        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.scoreValue = scoreValue;
    }

    // Preset patterns
    public Enemy(
        float x,
        float y,
        float width,
        float height,
        SpriteBatch batch,
        Texture texture,
        String name,
        int hp,
        long scoreValue
    ) {
        super(x, y, width, height, 0, batch, texture);

        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.scoreValue = scoreValue;
    }

    public boolean canShoot(float delta) {

        shootTimer += delta;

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

    public void setShootTiming(
        float shootDelay,
        float shootInterval,
        int maxShots
    ) {
        this.shootDelay = shootDelay;
        this.shootInterval = shootInterval;
        this.maxShots = maxShots;
    }

    // Setters
    public void setHp(int hp) {
        this.hp = Math.max(0, hp);
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setScoreValue(long scoreValue) {
        this.scoreValue = scoreValue;
    }

    // Getters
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

    public int getDamage() {
        return this.power;
    }

    public int getShotsFired() {
        return shotsFired;
    }

    public float getShootTimer() {
        return shootTimer;
    }

    public float getShootDelay() {
        return shootDelay;
    }

    public float getShootInterval() {
        return shootInterval;
    }

    public int getMaxShots() {
        return maxShots;
    }

    // Summon animation
    public void startSummon(SummonAnimation animation) {

        this.summon = animation;

        faceInitialHeading();

        animation.start(
            x + width / 2f,
            y + height / 2f,
            Math.max(width, height)
        );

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
                return;
            }

            summon = null;
            setAlpha(1f);
            setScale(1f);
        }

        super.update(delta);
    }

    @Override
    public void render() {

        if (summon != null) {
            summon.renderBack(batch);
        }

        super.render();

        if (summon != null) {
            summon.renderFront(batch);
        }
    }

    private void faceInitialHeading() {

        if (!rotateToHeading || movementPattern == null) {
            return;
        }

        float ox = x;
        float oy = y;

        movementPattern.move(this, 0.001f);

        float dx = x - ox;
        float dy = y - oy;

        x = ox;
        y = oy;

        if (dx != 0f || dy != 0f) {
            rotation = (float) Math.toDegrees(
                Math.atan2(dy, dx)
            ) - spriteFacing;
        }
    }

    public boolean takeDamage(int damage) {

        if (!damageable || summon != null) {
            return false;
        }

        boolean wasAlive = isAlive();

        this.hp -= damage;

        if (this.hp < 0) {
            this.hp = 0;
        }

        if (wasAlive && this.hp == 0) {
            destroy();
            return true;
        }

        return false;
    }

    public boolean isAlive() {
        return this.hp > 0;
    }

    public boolean handleCCD() {

        if (this.collisionCooldown != 0) {

            long record = System.currentTimeMillis();

            if ((record - lastcollision) >= collisionCooldown * 1000L) {
                lastcollision = record;
                return true;
            }
        }

        return false;
    }

    public ItemType getItemDrop() {
        return itemDrop;
    }

    public void setItemDrop(ItemType itemDrop) {
        this.itemDrop = itemDrop;
    }

    public boolean isDamageable() {
        return damageable;
    }

    public void setDamageable(boolean damageable) {
        this.damageable = damageable;
    }

    public boolean isCollidable() {
        return collidable;
    }

    public void setCollidable(boolean collidable) {
        this.collidable = collidable;
    }

    public void setShotHitboxSize(float width, float height) {
        this.shotHitboxWidth = width;
        this.shotHitboxHeight = height;
    }

    // Restore enemy state from save data
    public void restoreEnemy(
        int hp,
        float x,
        float y,
        float shootTimer,
        int shotsFired
    ) {

        this.hp = Math.max(0, Math.min(hp, maxHp));

        this.x = x;
        this.y = y;

        this.shootTimer = Math.max(0f, shootTimer);

        this.shotsFired = Math.max(
            0,
            Math.min(shotsFired, maxShots)
        );

        if (this.hp > 0) {
            this.active = true;
        } else {
            this.destroy();
        }

        setAlpha(1f);
        setScale(1f);
    }

    public void restoreShootingState(
        float shootDelay,
        float shootInterval,
        int maxShots
    ) {

        this.shootDelay = shootDelay;
        this.shootInterval = shootInterval;
        this.maxShots = Math.max(1, maxShots);

        this.shotsFired = Math.min(
            this.shotsFired,
            this.maxShots
        );
    }
}
