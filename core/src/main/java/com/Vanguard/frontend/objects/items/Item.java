
package com.Vanguard.frontend.objects.items;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.patterns.itemStrategy.FloatingBobbingMovement;
import com.Vanguard.frontend.objects.patterns.itemStrategy.ItemMovementPattern;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Item extends GameObject {

    private float speed;
    private float vx;
    private float vy;
    private SpriteBatch batch;
    private ItemType itemType;
    private ItemMovementPattern movementPattern;
    private float duration = 5f;
    private boolean collected = false;

    public Item(
        float x,
        float y,
        float speed,
        SpriteBatch batch,
        Texture texture,
        ItemType itemType
    ) {
        super(x, y, 16, 16, speed, batch, texture);

        this.vx = 0f;
        this.vy = -speed;
        this.speed = speed;
        this.batch = batch;
        this.itemType = itemType;
    }

    public Item(
        float x,
        float y,
        float width,
        float height,
        float speed,
        SpriteBatch batch,
        Texture texture,
        ItemType itemType
    ) {
        super(x, y, width, height, speed, batch, texture);

        this.vx = 0f;
        this.vy = -speed;
        this.speed = speed;
        this.batch = batch;
        this.itemType = itemType;
        this.movementPattern = createMovementPattern(itemType, speed);
    }

    private ItemMovementPattern createMovementPattern(
        ItemType type,
        float speed
    ) {
        return new FloatingBobbingMovement(speed, 15f, 4f);
    }

    public void updateMovementStrategy(float delta) {

        if (isDestroyed() || movementPattern == null) {
            return;
        }

        movementPattern.move(this, delta);
    }

    public void update(float delta) {

        if (collected || isDestroyed()) {
            return;
        }

        super.update(delta);

        this.x += vx * delta;
        this.y += vy * delta;

        this.duration -= delta;

        if (duration < 0) {
            destroy();
        }
    }

    public void updateMovementStrategy(Item item) {

        if (isDestroyed()) {
            return;
        }

        ItemType type = item.getItemType();

        if (type != null) {
            switch (type) {
                case SHOTPATT -> {
                }
            }
        }
    }

    @Override
    public void setSpeed(float speed) {

        this.speed = speed;
        super.setSpeed(speed);

        if (movementPattern instanceof FloatingBobbingMovement bobbing) {
            bobbing.setFallSpeed(speed);
        }
    }

    public ItemType getItemType() {
        return itemType;
    }

    public float getItemSpeed() {
        return speed;
    }

    public float getVx() {
        return vx;
    }

    public float getVy() {
        return vy;
    }

    public float getDuration() {
        return duration;
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }

    public void restoreItem(
        float x,
        float y,
        float speed,
        float vx,
        float vy,
        float duration,
        boolean collected
    ) {

        this.x = x;
        this.y = y;

        this.speed = speed;
        super.setSpeed(speed);

        this.vx = vx;
        this.vy = vy;

        this.duration = Math.max(0f, duration);
        this.collected = collected;

        if (this.duration > 0f && !collected) {
            this.active = true;
        } else {
            this.destroy();
        }
    }
}
