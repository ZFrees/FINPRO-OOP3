package com.Vanguard.frontend.objects;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

public class GameObject implements Collidable{
    protected float x;
    protected float y;
    protected float width;
    protected float height;
    protected float speed;
    protected Animation<TextureRegion> animation;
    protected float stateTime = 0f;
    protected boolean active = true;
    protected SpriteBatch batch;
    protected Texture texture;
    protected TextureRegion spriteRegion;

    protected Polygon shotHitbox;
    private Texture sprite;

    // Efek visual (dipakai animasi summon, rotasi musuh, dll.)
    protected float rotation = 0f;
    protected float alpha = 1f;   // 1 = opaque
    protected float scale = 1f;   // 1 = ukuran normal, diskalakan di sekitar titik tengah sprite

    public GameObject(float x, float y, float width, float height, float speed, SpriteBatch batch, Texture texture){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.batch = batch;
        this.texture = texture;
        if (texture != null) {
            this.spriteRegion = new TextureRegion(texture);
        }

        //default shot hitbox in the form of triangle, following width nheight
        float centerX = width / 2f;
        float centerY = height / 2f;

        float[] vertices = {
            centerX, centerY + height / 4,
            centerX - width / 4, centerY - height / 4,
            centerX + width / 4, centerY - height / 4
        };

        this.shotHitbox = new Polygon(vertices);
        this.shotHitbox.setOrigin(width / 2f, height / 2f);
        this.shotHitbox.setPosition(x, y);
    }

    public void update(float delta){
        this.stateTime += delta;
        if (this.shotHitbox != null) {
            this.shotHitbox.setPosition(this.x, this.y);
        }
    }

    public boolean isOffScreen(float screenWidth, float screenHeight) {
        return this.x < -75f || this.x > screenWidth + 75f || this.y < -75f || this.y > screenHeight + 75f;
    }

    public void render() {
        render(this.batch);
    }

    public void render(SpriteBatch batch) {
        if (batch == null || !active) return;

        TextureRegion region = null;
        if (animation != null) {
            region = animation.getKeyFrame(stateTime, true);
        } else if (spriteRegion != null) {
            region = spriteRegion;
        } else if (texture != null) {
            region = new TextureRegion(texture);
        }
        if (region == null) return;

        float prevColor = batch.getPackedColor();
        if (alpha < 1f) batch.setColor(1f, 1f, 1f, alpha);

        boolean plain = rotation == 0f && scale == 1f;
        if (plain && animation == null && spriteRegion == null) {
            batch.draw(texture, this.x, this.y);   // perilaku lama Jaysen: Texture tanpa region digambar apa adanya
        } else if (plain) {
            batch.draw(region, this.x, this.y, this.width, this.height);
        } else {
            batch.draw(region, this.x, this.y, width / 2f, height / 2f, width, height, scale, scale, rotation);
        }

        batch.setPackedColor(prevColor);
    }

    public boolean isDestroyed() {
        if(!this.active){
            return true;
        }
        return false;
    }

    //overrides
    @Override
    public Polygon getCoreHitbox() {
        return this.shotHitbox;
    }

    @Override
    public void onCollision(Collidable other) {
        //to be overridden
    }

    public void destroy() {
        this.active = false;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getHeight() {
        return height;
    }

    public float getWidth() {
        return width;
    }

    public float getSpeed() {
        return speed;
    }

    public Animation<TextureRegion> getAnimation() {
        return animation;
    }

    public float getStateTime() {
        return stateTime;
    }

    public boolean isActive(){
        return active;
    }

    public void setWidth(float width) {
        if (width > 0) this.width = width;
    }

    public void setHeight(float height) {
        if (height > 0) this.height = height;
    }

    public void setSpeed(float speed) {
        if (speed >= 0) this.speed = speed;
    }

    public void setX(float x){
        this.x = x;
        if (this.shotHitbox != null) {
            this.shotHitbox.setPosition(this.x, this.y);
        }
    }

    public void setY(float y){
        this.y = y;
        if (this.shotHitbox != null) {
            this.shotHitbox.setPosition(this.x, this.y);
        }
    }

    public void setSprite(Texture sprite) {
        this.sprite = sprite;
        this.texture = sprite;
        this.spriteRegion = (sprite != null) ? new TextureRegion(sprite) : null;
    }

    public void setSprite(TextureRegion spriteRegion) {
        this.spriteRegion = spriteRegion;
        if (spriteRegion != null) {
            if (this.width <= 0) this.width = spriteRegion.getRegionWidth();
            if (this.height <= 0) this.height = spriteRegion.getRegionHeight();
        }
    }

    public TextureRegion getSpriteRegion() {
        return spriteRegion;
    }

    public void setAnimation(Animation<TextureRegion> animation) {
        if(this.animation != animation){
            this.animation = animation;
            this.stateTime = 0f;
        }
    }

    public float getRotation() { return rotation; }
    public float getAlpha() { return alpha; }
    public float getScale() { return scale; }

    public void setRotation(float rotation) { this.rotation = rotation; }
    public void setAlpha(float alpha) { this.alpha = Math.max(0f, Math.min(1f, alpha)); }
    public void setScale(float scale) { if (scale > 0f) this.scale = scale; }

    public void setActive(boolean active) { this.active = active; }

    public void setStateTime(float stateTime) { this.stateTime = stateTime; }
}
