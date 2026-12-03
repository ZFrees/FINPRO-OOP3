package com.Vanguard.frontend.objects;

import com.Vanguard.frontend.objects.specials.SpecialAttack;
import com.Vanguard.frontend.objects.specials.SpecialWeapon;
import com.Vanguard.frontend.objects.patterns.ShootingPattern;
import com.Vanguard.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.Vanguard.frontend.systems.BulletManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.List;

public class Player extends EntityShooter {

    private int hp;
    private int power;
    private int score;
    private float lastBullet;
    private float lastSpecial;
    private int items;
    private Texture bulletTexture;

    private final List<SpecialWeapon> specialWeapons;
    private int specialIndex = 0;

    public static final int MAX_LEVEL = 10;
    private static final float MAX_SPREAD_DEG = 120f;
    private static final float BULLET_SPEED = 800f;
    private static final int BULLET_DAMAGE = 10;
    private static final float FIRE_INTERVAL = 0.15f;

    private static final float STRAIGHT_SPEED = 800f;
    private static final float STRAIGHT_SPACING = 3f;
    private static final String STRAIGHT_SPRITE = "straight";

    public static final int WEAPON_SPRAY = 0;
    public static final int WEAPON_STRAIGHT = 1;

    private int weapon = WEAPON_SPRAY;

    private final ShootingPattern[][] patterns = buildPatterns();

    private static ShootingPattern[][] buildPatterns() {

        ShootingPattern[][] result = new ShootingPattern[2][MAX_LEVEL];

        for (int level = 1; level <= MAX_LEVEL; level++) {

            float spread = MAX_SPREAD_DEG * (level - 1) / (MAX_LEVEL - 1);

            result[WEAPON_SPRAY][level - 1] =
                new SpreadShot(
                    BULLET_SPEED,
                    2 * level - 1,
                    spread,
                    BULLET_DAMAGE
                );

            result[WEAPON_STRAIGHT][level - 1] =
                new SpreadShot(
                    STRAIGHT_SPEED,
                    level,
                    0f,
                    BULLET_DAMAGE * 2,
                    STRAIGHT_SPACING,
                    null,
                    null,
                    STRAIGHT_SPRITE
                );
        }

        return result;
    }

    public Player(
        int hp,
        int power,
        float speed,
        SpriteBatch batch,
        Texture texture,
        Texture bulletTexture,
        List<SpecialWeapon> specialWeapons
    ) {

        super(
            280,
            50,
            texture.getWidth(),
            texture.getHeight(),
            speed,
            batch,
            texture,
            null,
            null
        );

        this.hp = hp;
        this.power = clampLevel(power);
        this.bulletTexture = bulletTexture;
        this.specialWeapons = List.copyOf(specialWeapons);
    }

    public void input(float delta) {

        if (Gdx.input.isKeyPressed(Input.Keys.W)
            || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            y += speed * delta;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.S)
            || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            y -= speed * delta;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.A)
            || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            x -= speed * delta;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.D)
            || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            x += speed * delta;
        }

        x = Math.max(20, Math.min(
            Gdx.graphics.getWidth() - 20 - width,
            x
        ));

        y = Math.max(20, Math.min(
            Gdx.graphics.getHeight() - 20 - height,
            y
        ));
    }

    public void shootBullet(BulletManager bulletManager) {

        lastBullet += Gdx.graphics.getDeltaTime();

        if (Gdx.input.isKeyPressed(Input.Keys.Z)
            && lastBullet >= FIRE_INTERVAL) {

            lastBullet = 0;

            float originX = this.x + width / 2f;
            float originY = this.y + height;

            patterns[weapon][power - 1].execute(
                originX,
                originY,
                bulletManager,
                true
            );
        }
    }

    public SpecialAttack shootSpecial() {

        lastSpecial += Gdx.graphics.getDeltaTime();

        if (specialWeapons.isEmpty()) {
            return null;
        }

        SpecialWeapon special = specialWeapons.get(specialIndex);

        if (Gdx.input.isKeyJustPressed(Input.Keys.X)
            && lastSpecial >= special.getCooldown()) {

            lastSpecial = 0;

            return special.fire(
                x + width / 2f,
                y + height,
                power
            );
        }

        return null;
    }

    public void switchSpecial() {

        if (!specialWeapons.isEmpty()) {
            specialIndex = (specialIndex + 1) % specialWeapons.size();
        }
    }

    public SpecialWeapon getCurrentSpecial() {

        return specialWeapons.isEmpty()
            ? null
            : specialWeapons.get(specialIndex);
    }

    public void switchWeapon() {

        weapon = (weapon == WEAPON_SPRAY)
            ? WEAPON_STRAIGHT
            : WEAPON_SPRAY;
    }

    public int getWeapon() {
        return weapon;
    }

    public boolean takeDamage(int damage) {

        if (!active) {
            return false;
        }

        hp = Math.max(0, hp - damage);

        if (hp == 0) {
            destroy();
            return true;
        }

        return false;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    @Override
    public void update(float delta) {

        super.update(delta);
        input(delta);
    }

    public int getHp() {
        return hp;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = clampLevel(power);
    }

    private static int clampLevel(int p) {
        return Math.max(1, Math.min(MAX_LEVEL, p));
    }

    public float getSpeed() {
        return speed;
    }

    public int getScore() {
        return score;
    }

    public void addHp(int hp) {
        this.hp += hp;
    }

    public void addScore(int score) {
        this.score += score;
    }

    public int getSpecialIndex() {
        return specialIndex;
    }

    public void restorePlayer(
        int hp,
        int power,
        int score,
        float x,
        float y,
        int weapon,
        int specialIndex
    ) {

        this.hp = Math.max(0, hp);
        this.power = clampLevel(power);
        this.score = Math.max(0, score);

        this.x = x;
        this.y = y;

        if (weapon == WEAPON_SPRAY || weapon == WEAPON_STRAIGHT) {
            this.weapon = weapon;
        }

        if (!specialWeapons.isEmpty()) {
            this.specialIndex = Math.max(
                0,
                Math.min(specialIndex, specialWeapons.size() - 1)
            );
        }

        if (this.hp > 0) {
            this.active = true;
        } else {
            this.destroy();
        }
    }
}
