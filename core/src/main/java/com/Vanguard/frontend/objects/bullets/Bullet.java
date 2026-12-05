package com.Vanguard.frontend.objects.bullets;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.badlogic.gdx.Gdx;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.Vanguard.frontend.objects.patterns.bulletStrategy.LinearBulletMovement;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Polygon;

public class Bullet extends GameObject {
    private static final BulletMovementPattern DEFAULT_MOVEMENT = new LinearBulletMovement();
    private BulletType bulletType;
    private int damage;
    private boolean playerBullet;
    private int bounces = 0;   // dipakai BouncingBulletMovement
    private SpriteBatch batch;
    private Texture texture;
    private boolean grazed = false;
    float vx, vy;
    private float angle = 90f;
    private BulletMovementPattern movementPattern = DEFAULT_MOVEMENT;

    public Bullet(float x, float y, int damage, float speed, SpriteBatch batch, Texture texture, BulletType bulletType){
        super(x, y, 8, 8, speed, batch, texture);
        this.vx = 0;
        this.vy = speed;
        this.damage = damage;
        this.speed = speed;   // field speed milik GameObject (dibaca juga oleh pola gerak peluru)
        this.batch = batch;
        this.texture = texture;
        this.bulletType = bulletType;
        if (texture != null) {
            this.spriteRegion = new TextureRegion(texture);
        }
    }

    public Bullet(float x, float y, float speed, BulletType bulletType, int damage) {
        this(x, y, damage, speed, null, null, bulletType);
    }

    public Bullet(float x, float y, BulletType bulletType, int damage) {
        this(x, y, damage, 0f, null, null, bulletType);
    }

    public void init(float x, float y, float vx, float vy, BulletType bulletType, int damage, boolean playerBullet) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;

        this.angle = (float) Math.toDegrees(Math.atan2(vy, vx));
        this.speed = (float) Math.hypot(vx, vy);
        this.bulletType = bulletType;   // peluru dari pool bisa berganti jenis
        this.damage = damage;
        this.playerBullet = playerBullet;
        this.bounces = 0;
        this.movementPattern = DEFAULT_MOVEMENT;
        this.grazed = false;
        this.stateTime = 0f;
        this.active = true;
        if (this.shotHitbox != null) {
            this.shotHitbox.setPosition(this.x, this.y);
        }
    }

    public void init(float x, float y, float vx, float vy, int damage, boolean playerBullet, Texture texture, BulletType bulletType) {
        init(x, y, vx, vy, bulletType, damage, playerBullet);
        this.texture = texture;
        if (texture != null) {
            this.spriteRegion = new TextureRegion(texture);
            this.width = texture.getWidth();
            this.height = texture.getHeight();
        }
        this.stateTime = 0f;
        this.active = true;
    }

    @Override
    public void setSprite(TextureRegion spriteRegion) {
        super.setSprite(spriteRegion);
        if (spriteRegion != null) {
            this.width = spriteRegion.getRegionWidth();
            this.height = spriteRegion.getRegionHeight();
        }
    }

    @Override
    public void setSprite(Texture sprite) {
        super.setSprite(sprite);
        this.texture = sprite;
        if (sprite != null) {
            this.width = sprite.getWidth();
            this.height = sprite.getHeight();
        }
    }

    @Override
    public void update(float delta){
        super.update(delta);   // GameObject.update sudah menambah stateTime (jangan ditambah dua kali)
        if (movementPattern != null) {
            movementPattern.move(this, delta);
        } else {
            this.x += vx * delta;
            this.y += vy * delta;
        }
        if (this.shotHitbox != null) {
            this.shotHitbox.setPosition(this.x, this.y);
        }
    }

    //getters
    public float getVx() { return (float) Math.cos(Math.toRadians(angle)) * speed; }
    public float getVy() { return (float) Math.sin(Math.toRadians(angle)) * speed; }
    public float getAngle() { return angle; }
    public int getDamage() { return damage; }
    public boolean isPlayerBullet() { return playerBullet; }
    public Polygon getShotHitbox() { return getCoreHitbox(); }
    public boolean hasBeenGrazed() { return grazed; }

    //setters
    public void setAngle(float angleDegrees) { this.angle = angleDegrees; }
    public void setGrazed(boolean grazed) { this.grazed = grazed; }

    @Override
    public void render() {
        render(this.batch);
    }

    @Override
    public void render(SpriteBatch targetBatch) {
        if (!active || targetBatch == null) return;

        TextureRegion region = this.spriteRegion;
        if (region == null) {
            if (texture == null) return;
            region = this.spriteRegion = new TextureRegion(texture);   // cached
        }

        targetBatch.draw(region,
            x, y,                          // bottom-left, matches the hitbox
            width / 2f, height / 2f,
            width, height,
            1f, 1f,
            angle - 90f);
    }

    public BulletType getBulletType() {
        return bulletType;
    }

    public BulletMovementPattern getMovementPattern() { return movementPattern; }
    public void setMovementPattern(BulletMovementPattern pattern) {
        this.movementPattern = (pattern != null) ? pattern : DEFAULT_MOVEMENT;
    }

    //bouncy stuff
    public int getBounces() { return bounces; }
    public void addBounce() { bounces++; }
}
