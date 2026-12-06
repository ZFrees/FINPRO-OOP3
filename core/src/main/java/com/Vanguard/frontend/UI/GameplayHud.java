package com.Vanguard.frontend.UI;

import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.Player.PowerUpAbility;
import com.Vanguard.frontend.observers.GameObserver;
import com.Vanguard.frontend.systems.AssetManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;

import java.util.List;

/**
 * HUD Gameplay (640x480 UiSpace):
 * - Pojok kiri atas: SCORE dengan font 236_Smudger LET.ttf
 * - Pojok kanan bawah:
 *   * Kotak ikon ability dengan animasi roulette acak 5 ikon ala Mario Kart
 *   * 7 Heart (HP) di baris atas sebelah kiri kotak ikon
 *   * 5 Star (kuota ability) di baris bawah sebelah kiri kotak ikon
 */
public class GameplayHud implements GameObserver {

    private static final String FONT_PATH = "236_Smudger LET.ttf";

    private static final float MARGIN_LEFT = 16f;
    private static final float MARGIN_TOP = 16f;
    private static final float MARGIN_RIGHT = 16f;
    private static final float MARGIN_BOTTOM = 16f;

    // Ukuran proporsional pada ruang 640x480 untuk 7 Heart & 5 Star
    private static final float ICON_BOX_SIZE = 46f;
    private static final float ICON_INNER_PADDING = 3f;
    private static final float STATUS_ICON_SIZE = 16f;
    private static final float STATUS_ICON_GAP = 3f;
    private static final float GROUP_GAP = 10f;

    // Konfigurasi animasi roulette 5 ability ala Mario Kart
    private static final float ROULETTE_DURATION = 1.15f;
    private static final String[] ROULETTE_KEYS = {
        "Time_Icon", "Shield_Icon", "Plane_Icon", "Rocket_Icon", "Missile_Icon"
    };

    private final SpriteBatch batch = new SpriteBatch();
    private final OrthographicCamera camera = UiSpace.createCamera();
    private final Texture pixel = UiSpace.createPixel();

    private final BitmapFont scoreFont;
    private final BitmapFont levelFont;

    private int observedHp = Player.MAX_PLAYER_HP;
    private int observedLives = 3;
    private long observedScore = 0L;

    // State animasi roulette
    private PowerUpAbility lastFrontAbility = null;
    private int lastQueueSize = 0;
    private float rouletteTimer = 0f;
    private float rouletteStepAccum = 0f;
    private int rouletteIndex = 0;

    public GameplayHud() {
        this.scoreFont = loadCustomFont(FONT_PATH, 16, 1.5f);
        this.levelFont = loadCustomFont(FONT_PATH, 10, 1.0f);

        applyNearestFilter("heart_active");
        applyNearestFilter("heart_inactive");
        applyNearestFilter("star_active");
        applyNearestFilter("star_inactive");
    }

    private BitmapFont loadCustomFont(String internalPath, int size, float borderWidth) {
        try {
            if (Gdx.files != null && Gdx.files.internal(internalPath).exists()) {
                FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(internalPath));
                FreeTypeFontParameter param = new FreeTypeFontParameter();
                param.size = size;
                param.color = Color.WHITE;
                param.borderWidth = borderWidth;
                param.borderColor = new Color(0.05f, 0.08f, 0.14f, 0.95f);
                param.minFilter = Texture.TextureFilter.Linear;
                param.magFilter = Texture.TextureFilter.Linear;

                BitmapFont generated = generator.generateFont(param);
                generator.dispose();
                return generated;
            }
        } catch (Exception ignored) {
        }
        BitmapFont fallback = new BitmapFont();
        fallback.getData().setScale(size / 14f);
        return fallback;
    }

    private void applyNearestFilter(String key) {
        TextureRegion reg = AssetManager.getInstance().getTextureRegion(key);
        if (reg != null && reg.getTexture() != null) {
            reg.getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
    }

    public void reset() {
        observedHp = Player.MAX_PLAYER_HP;
        observedScore = 0L;
        lastFrontAbility = null;
        lastQueueSize = 0;
        rouletteTimer = 0f;
        rouletteStepAccum = 0f;
        rouletteIndex = 0;
    }

    public void update(float delta, Player player) {
        if (player == null) return;
        this.observedHp = player.getHp();
        this.observedScore = player.getScore();

        List<PowerUpAbility> queue = player.getQueuedPowerUps();
        int currentSize = queue.size();
        PowerUpAbility currentFront = queue.isEmpty() ? null : queue.get(0);

        boolean pickedIntoEmptySlot = (lastQueueSize == 0 && currentSize > 0);
        boolean shiftedToNextSlot = (currentSize > 0 && currentSize < lastQueueSize && currentFront != null);

        if (pickedIntoEmptySlot || shiftedToNextSlot) {
            rouletteTimer = ROULETTE_DURATION;
            rouletteStepAccum = 0f;
            rouletteIndex = MathUtils.random(ROULETTE_KEYS.length - 1);
        } else if (currentFront == null) {
            rouletteTimer = 0f;
        }

        lastQueueSize = currentSize;
        lastFrontAbility = currentFront;

        if (rouletteTimer > 0f) {
            rouletteTimer = Math.max(0f, rouletteTimer - delta);
            float progress = 1f - (rouletteTimer / ROULETTE_DURATION);
            float stepInterval = MathUtils.lerp(0.045f, 0.16f, progress * progress);

            rouletteStepAccum += delta;
            if (rouletteStepAccum >= stepInterval) {
                rouletteStepAccum = 0f;
                rouletteIndex = (rouletteIndex + 1) % ROULETTE_KEYS.length;
            }
        }
    }

    public void render(Player player) {
        if (player == null) return;

        int hp = MathUtils.clamp(player.getHp(), 0, Player.MAX_PLAYER_HP);
        int abilityCount = MathUtils.clamp(player.getPowerUpCount(), 0, Player.MAX_POWERUP_STACK);
        long currentScore = player.getScore();

        float boxX = UiSpace.WIDTH - MARGIN_RIGHT - ICON_BOX_SIZE;
        float boxY = MARGIN_BOTTOM;

        float statusRightX = boxX - GROUP_GAP;
        float heartY = boxY + ICON_BOX_SIZE - STATUS_ICON_SIZE - 3f;
        float starY = boxY + 3f;

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.setColor(Color.WHITE);

        // 0. Render SCORE (Points) di pojok kiri atas
        renderScoreTopLeft(currentScore);

        // 1. Render 7 Heart (baris atas)
        renderStatusRow("heart_active", "heart_inactive", hp, Player.MAX_PLAYER_HP, statusRightX, heartY);

        // 2. Render 5 Star (baris bawah)
        renderStatusRow("star_active", "star_inactive", abilityCount, Player.MAX_POWERUP_STACK, statusRightX, starY);

        // 3. Render bingkai kotak ikon ability & isi ikonnya
        renderAbilitySlot(player, boxX, boxY);

        batch.setColor(Color.WHITE);
        batch.end();
    }

    private void renderScoreTopLeft(long score) {
        float topY = UiSpace.HEIGHT - MARGIN_TOP;

        scoreFont.getData().setScale(0.75f);
        scoreFont.setColor(0.45f, 0.92f, 1f, 1f);
        scoreFont.draw(batch, "SCORE", MARGIN_LEFT, topY);

        scoreFont.getData().setScale(1.0f);
        scoreFont.setColor(Color.WHITE);
        String formattedPoints = String.format("%08d", Math.max(0L, score));
        scoreFont.draw(batch, formattedPoints, MARGIN_LEFT, topY - 16f);
    }

    private void renderStatusRow(String activeKey, String inactiveKey, int activeCount, int maxSlots,
                                 float rightEdgeX, float y) {
        AssetManager assets = AssetManager.getInstance();
        TextureRegion activeTex = assets.getTextureRegion(activeKey);
        TextureRegion inactiveTex = assets.getTextureRegion(inactiveKey);

        float totalWidth = maxSlots * STATUS_ICON_SIZE + (maxSlots - 1) * STATUS_ICON_GAP;
        float startX = rightEdgeX - totalWidth;

        for (int i = 0; i < maxSlots; i++) {
            TextureRegion tex = (i < activeCount) ? activeTex : inactiveTex;
            if (tex != null) {
                float drawX = startX + i * (STATUS_ICON_SIZE + STATUS_ICON_GAP);
                batch.draw(tex, drawX, y, STATUS_ICON_SIZE, STATUS_ICON_SIZE);
            }
        }
    }

    private void renderAbilitySlot(Player player, float boxX, float boxY) {
        batch.setColor(0.05f, 0.08f, 0.14f, 0.72f);
        batch.draw(pixel, boxX, boxY, ICON_BOX_SIZE, ICON_BOX_SIZE);

        if (rouletteTimer > 0f) {
            batch.setColor(1f, 0.85f, 0.2f, 0.95f);
        } else if (lastFrontAbility != null) {
            batch.setColor(0.35f, 0.9f, 1f, 0.95f);
        } else {
            batch.setColor(0.4f, 0.45f, 0.55f, 0.65f);
        }
        drawBoxBorder(boxX, boxY, ICON_BOX_SIZE, ICON_BOX_SIZE, 1.5f);
        batch.setColor(Color.WHITE);

        String iconKey = null;
        if (rouletteTimer > 0f) {
            iconKey = ROULETTE_KEYS[rouletteIndex];
        } else if (lastFrontAbility != null) {
            iconKey = mapAbilityToIconKey(lastFrontAbility);
        }

        if (iconKey != null) {
            TextureRegion iconTex = AssetManager.getInstance().getTextureRegion(iconKey);
            if (iconTex != null) {
                float innerSize = ICON_BOX_SIZE - ICON_INNER_PADDING * 2f;
                float popScale = (rouletteTimer <= 0f && lastFrontAbility != null) ? 1.0f : 0.94f;
                float drawSize = innerSize * popScale;
                float offset = (ICON_BOX_SIZE - drawSize) / 2f;
                batch.draw(iconTex, boxX + offset, boxY + offset, drawSize, drawSize);
            }

            if (rouletteTimer <= 0f && lastFrontAbility != null) {
                int lvl = player.getAbilityLevel(lastFrontAbility);
                levelFont.setColor(Color.GOLD);
                levelFont.draw(batch, "L" + lvl, boxX, boxY + ICON_BOX_SIZE - 3f, ICON_BOX_SIZE - 3f, Align.right, false);
                levelFont.setColor(Color.WHITE);
            }
        }
    }

    private void drawBoxBorder(float x, float y, float w, float h, float thickness) {
        batch.draw(pixel, x, y, w, thickness);
        batch.draw(pixel, x, y + h - thickness, w, thickness);
        batch.draw(pixel, x, y, thickness, h);
        batch.draw(pixel, x + w - thickness, y, thickness, h);
    }

    private String mapAbilityToIconKey(PowerUpAbility ability) {
        return switch (ability) {
            case SLOW_MOTION -> "Time_Icon";
            case SHIELD -> "Shield_Icon";
            case WINGMAN_SUPPORT -> "Plane_Icon";
            case ROCKET -> "Rocket_Icon";
            case MISSILE -> "Missile_Icon";
        };
    }

    @Override
    public void onScoreChanged(long newScore) {
        this.observedScore = newScore;
    }

    @Override
    public void onHpChanged(int currentHp) {
        this.observedHp = currentHp;
    }

    @Override
    public void onSpellCardsChanged(int currentSpellCards) {
    }

    @Override
    public void onPowerChanged(int currentPower) {
    }

    @Override
    public void onGrazeChanged(int currentGraze) {
    }

    @Override
    public void onLivesChanged(int currentLives) {
        this.observedLives = currentLives;
    }

    public void dispose() {
        batch.dispose();
        pixel.dispose();
        scoreFont.dispose();
        levelFont.dispose();
    }
}
