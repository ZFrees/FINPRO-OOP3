package com.Vanguard.frontend.objects.items;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.patterns.itemStrategy.BounceAndRestMovement;
import com.Vanguard.frontend.objects.patterns.itemStrategy.FloatingBobbingMovement;
import com.Vanguard.frontend.objects.patterns.itemStrategy.ItemMovementPattern;
import com.Vanguard.frontend.objects.patterns.itemStrategy.MagneticHomingMovement;
import com.Vanguard.frontend.objects.patterns.itemStrategy.SineWaveDriftMovement;
import com.Vanguard.frontend.systems.AssetManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

public class Item extends GameObject {
    private static final String[] BULLET_CYCLE_KEYS = {
        "item_bullet_vulcan", "item_bullet_laser", "item_bullet_plasma"
    };
    private static final ItemType[] BULLET_CYCLE_TYPES = {
        ItemType.BULLET_VULCAN, ItemType.BULLET_LASER, ItemType.BULLET_PLASMA
    };

    private static final String[] MISSILE_CYCLE_KEYS = {
        "item_h_bullet", "item_m_bullet"
    };
    private static final ItemType[] MISSILE_CYCLE_TYPES = {
        ItemType.MISSILE_HOMING, ItemType.MISSILE_SEAL
    };

    private ItemType itemType;
    private ItemMovementPattern baseMovementPattern;
    private MagneticHomingMovement magneticMovement;
    private Player magnetOwner;
    private float duration = 12f;
    private boolean collected = false;

    private boolean bulletCycle = false;
    private boolean missileCycle = false;
    private int cycleIndex = 0;

    private float boostBounceRetriggerTimer = 0f;
    private float rotationAngle = 0f;
    private float rotationSpeed = 0f;

    public Item(float x, float y, ItemType itemType) {
        this(x, y, 20f, 20f, 45f, null, null, itemType);
    }

    public Item(float x, float y, float speed, SpriteBatch batch, Texture texture, ItemType itemType) {
        this(x, y, 20f, 20f, speed, batch, texture, itemType);
    }

    public Item(float x, float y, float width, float height, float speed, SpriteBatch batch, Texture texture, ItemType itemType) {
        super(x, y, width, height, speed, batch, texture);
        this.itemType = normalizeType(itemType);
        setupPatternAndAnimation(speed);
    }

    private static ItemType normalizeType(ItemType raw) {
        if (raw == null) return ItemType.POINTS;
        return switch (raw) {
            case SHOTPATT -> ItemType.BULLET_VULCAN;
            case MISSILE -> ItemType.MISSILE_HOMING;
            case POWERUPS -> ItemType.POWERUP;
            default -> raw;
        };
    }

    private void setupPatternAndAnimation(float speed) {
        AssetManager assets = AssetManager.getInstance();

        switch (this.itemType) {
            case BULLET_VULCAN, BULLET_LASER, BULLET_PLASMA -> {
                this.bulletCycle = true;
                this.cycleIndex = switch (this.itemType) {
                    case BULLET_LASER -> 1;
                    case BULLET_PLASMA -> 2;
                    default -> 0;
                };
                applyCycleFrame(assets);
                this.baseMovementPattern = new FloatingBobbingMovement(speed, 16f, 3.5f);
            }
            case MISSILE_HOMING, MISSILE_SEAL -> {
                this.missileCycle = true;
                this.cycleIndex = (this.itemType == ItemType.MISSILE_SEAL) ? 1 : 0;
                applyCycleFrame(assets);
                this.baseMovementPattern = new FloatingBobbingMovement(speed, 16f, 3.5f);
            }
            case POWERUP -> {
                Animation<TextureRegion> anim = assets.getAnimation("item_powerup");
                if (anim != null) setAnimation(anim);
                this.baseMovementPattern = new SineWaveDriftMovement(speed, 35f, 2.5f);
            }
            case FAIRY -> {
                Animation<TextureRegion> anim = assets.getAnimation("item_fairy");
                if (anim != null) setAnimation(anim);
                this.baseMovementPattern = new FloatingBobbingMovement(speed, 18f, 3.5f);
            }
            case BOOST -> {
                TextureRegion boostReg = assets.getTextureRegion("item_boost");
                if (boostReg != null) {
                    setSprite(boostReg);
                }
                float screenMaxX = (Gdx.graphics != null && Gdx.graphics.getWidth() > 0)
                    ? Gdx.graphics.getWidth() - 16f : 624f;
                float initialVx = (MathUtils.randomBoolean() ? 1f : -1f) * 340f;
                float initialVy = -210f;
                this.rotationSpeed = (initialVx >= 0f ? -1f : 1f) * 360f;
                this.baseMovementPattern = new BounceAndRestMovement(initialVx, initialVy, 16f, screenMaxX, 45f);
            }
            case POINTS -> {
                Animation<TextureRegion> anim = assets.getAnimation("item_points");
                if (anim != null) setAnimation(anim);
                this.baseMovementPattern = null;
            }
            default -> this.baseMovementPattern = new FloatingBobbingMovement(speed, 15f, 4f);
        }

        if (animation == null && spriteRegion == null) {
            TextureRegion fallback = assets.getTextureRegion(bulletCycle ? "item_vulcan" : "item_generic");
            if (fallback != null) {
                setSprite(fallback);
            }
        }
    }

    public void attachPlayerMagnet(Player player) {
        this.magnetOwner = player;
        if (player == null) return;
        if (this.itemType == ItemType.POINTS) {
            this.magneticMovement = new MagneticHomingMovement(player, 9999f, 45f, 360f, 8f);
        } else if (this.itemType == ItemType.BOOST) {
            this.magneticMovement = new MagneticHomingMovement(player, 65f, 0f, 320f, 7f);
        } else {
            this.magneticMovement = new MagneticHomingMovement(player, 110f, 55f, 340f, 7f);
        }
    }

    private void applyCycleFrame(AssetManager assets) {
        if (bulletCycle) {
            this.itemType = BULLET_CYCLE_TYPES[cycleIndex];
            Animation<TextureRegion> anim = assets.getAnimation(BULLET_CYCLE_KEYS[cycleIndex]);
            if (anim != null) {
                this.animation = anim;
                this.stateTime = 0f;
            }
        } else if (missileCycle) {
            this.itemType = MISSILE_CYCLE_TYPES[cycleIndex];
            Animation<TextureRegion> anim = assets.getAnimation(MISSILE_CYCLE_KEYS[cycleIndex]);
            if (anim != null) {
                this.animation = anim;
                this.stateTime = 0f;
            }
        }
    }

    @Override
    public void update(float delta) {
        if (collected || isDestroyed()) return;
        super.update(delta);

        if (animation != null && (bulletCycle || missileCycle)) {
            float cycleDuration = animation.getAnimationDuration();
            if (cycleDuration > 0f && stateTime >= cycleDuration) {
                if (bulletCycle) {
                    cycleIndex = (cycleIndex + 1) % BULLET_CYCLE_KEYS.length;
                } else {
                    cycleIndex = (cycleIndex + 1) % MISSILE_CYCLE_KEYS.length;
                }
                applyCycleFrame(AssetManager.getInstance());
            }
        }

        if (this.itemType == ItemType.BOOST) {
            if (baseMovementPattern instanceof BounceAndRestMovement bounce) {
                float screenMaxX = (Gdx.graphics != null && Gdx.graphics.getWidth() > 0)
                    ? Gdx.graphics.getWidth() - 16f : 624f;
                bounce.setMaxX(screenMaxX);

                if (Math.abs(bounce.getVx()) < 260f) {
                    float dir = (bounce.getVx() >= 0f) ? 1f : -1f;
                    bounce.setVx(dir * 320f);
                }

                boostBounceRetriggerTimer += delta;
                if (Math.abs(bounce.getVy()) < 35f || boostBounceRetriggerTimer >= 0.95f) {
                    boostBounceRetriggerTimer = 0f;
                    bounce.setVy(-MathUtils.random(140f, 220f));
                }

                this.rotationSpeed = (bounce.getVx() >= 0f ? -1f : 1f) * 360f;
            }
            this.rotationAngle = (this.rotationAngle + this.rotationSpeed * delta) % 360f;
        }

        boolean powerUpSlotFull = (this.itemType == ItemType.POWERUP || this.itemType == ItemType.POWERUPS)
            && magnetOwner != null && !magnetOwner.canPickPowerUp();

        if (powerUpSlotFull) {
            if (magneticMovement != null && magneticMovement.isMagnetized()) {
                attachPlayerMagnet(magnetOwner);
            }
            if (baseMovementPattern != null) {
                baseMovementPattern.move(this, delta);
            }
        } else if (magneticMovement != null && magneticMovement.isMagnetized()) {
            magneticMovement.move(this, delta);
        } else {
            if (baseMovementPattern != null) {
                baseMovementPattern.move(this, delta);
            }
            if (magneticMovement != null) {
                magneticMovement.move(this, delta);
            }
        }

        this.duration -= delta;
        if (this.duration <= 0f) {
            destroy();
        }
    }

    @Override
    public void render(SpriteBatch targetBatch) {
        if (targetBatch == null || isDestroyed() || collected) return;
        if (this.itemType == ItemType.BOOST && spriteRegion != null) {
            targetBatch.draw(
                spriteRegion,
                this.x, this.y,
                this.width / 2f, this.height / 2f,
                this.width, this.height,
                1f, 1f,
                this.rotationAngle
            );
        } else {
            super.render(targetBatch);
        }
    }

    @Override
    public void setSpeed(float speed) {
        super.setSpeed(speed);
        if (baseMovementPattern instanceof FloatingBobbingMovement bobbing) {
            bobbing.setFallSpeed(speed);
        } else if (baseMovementPattern instanceof SineWaveDriftMovement drift) {
            drift.setFallSpeed(speed);
        }
    }

    public ItemType getItemType() { return itemType; }

    public void markCollected() {
        this.collected = true;
        destroy();
    }

    public float getDuration() { return duration; }

    public void restoreState(float x, float y, float duration) {
        setX(x);
        setY(y);
        this.duration = Math.max(0.5f, duration);
    }
}
