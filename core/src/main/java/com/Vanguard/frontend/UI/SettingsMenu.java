package com.Vanguard.frontend.UI;

import com.Vanguard.frontend.systems.AudioManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

/**
 * Layar Settings Audio (UI/background_clean.png) dengan slider MUSIC dan SFX
 * yang terhubung langsung ke AudioManager.
 */
public class SettingsMenu {

    public enum Action { NONE, BACK }

    private static final String PREFS = "GalacticVanguard";
    private static final String PREF_MUSIC_VOL = "musicVolume";
    private static final String PREF_SFX_VOL = "sfxVolume";

    // Skala konversi dari gambar referensi 1678x937 ke UiSpace 640x480
    private static final float REF_W = 1678f;
    private static final float REF_H = 937f;
    private static final float SX = UiSpace.WIDTH / REF_W;
    private static final float SY = UiSpace.HEIGHT / REF_H;

    // Konstanta layout dari slider_layout.json
    private static final float TRACK_X = 652f * SX;
    private static final float TRACK_W = 374f * SX;
    private static final float TRACK_H = 59f * SY;

    private static final float FILL_X = 670f * SX;
    private static final float FILL_MAX_W = 338f * SX;
    private static final float FILL_H = 26f * SY;

    private static final float KNOB_W = 73f * SX;
    private static final float KNOB_H = 72f * SY;
    private static final float KNOB_MIN_X = 684f * SX;
    private static final float KNOB_MAX_X = 994f * SX;

    // Pusat Y masing-masing slider (konversi Y-down ke Y-up libGDX)
    private static final float MUSIC_CENTER_Y = UiSpace.HEIGHT - (430f * SY);
    private static final float SFX_CENTER_Y = UiSpace.HEIGHT - (656f * SY);

    // Area input (hit_area)
    private static final float HIT_X = 640f * SX;
    private static final float HIT_W = (1035f - 640f) * SX;
    private static final float HIT_H = 70f * SY;

    private static final Rectangle MUSIC_HIT = new Rectangle(HIT_X, MUSIC_CENTER_Y - HIT_H / 2f, HIT_W, HIT_H);
    private static final Rectangle SFX_HIT = new Rectangle(HIT_X, SFX_CENTER_Y - HIT_H / 2f, HIT_W, HIT_H);

    // Area klik ikon speaker kiri (mute 0%) & kanan (max 100%)
    private static final Rectangle MUSIC_MUTE_HIT = new Rectangle(215f, MUSIC_CENTER_Y - 16f, 28f, 32f);
    private static final Rectangle MUSIC_MAX_HIT = new Rectangle(397f, MUSIC_CENTER_Y - 16f, 32f, 32f);
    private static final Rectangle SFX_MUTE_HIT = new Rectangle(215f, SFX_CENTER_Y - 16f, 28f, 32f);
    private static final Rectangle SFX_MAX_HIT = new Rectangle(397f, SFX_CENTER_Y - 16f, 32f, 32f);

    private enum DragTarget { NONE, MUSIC, SFX }

    private final SpriteBatch batch = new SpriteBatch();
    private final OrthographicCamera camera = UiSpace.createCamera();
    private final BitmapFont font = new BitmapFont();

    private final Texture background = new Texture(Gdx.files.internal("UI/background_clean.png"));
    private final Texture trackTex = new Texture(Gdx.files.internal("UI/slider_track.png"));
    private final Texture fillTex = new Texture(Gdx.files.internal("UI/slider_fill.png"));
    private final Texture knobTex = new Texture(Gdx.files.internal("UI/slider_knob.png"));
    private final TextureRegion fillClipRegion = new TextureRegion(fillTex);

    private DragTarget dragging = DragTarget.NONE;
    private int selectedRow = 0; // 0 = MUSIC, 1 = SFX
    private float sfxPreviewCooldown = 0f;

    public SettingsMenu() {
        loadSavedVolumes();
    }

    private void loadSavedVolumes() {
        try {
            Preferences prefs = Gdx.app.getPreferences(PREFS);
            AudioManager audio = AudioManager.getInstance();
            float savedMusic = prefs.getFloat(PREF_MUSIC_VOL, audio.getMusicVolume());
            float savedSfx = prefs.getFloat(PREF_SFX_VOL, audio.getSfxVolume());
            audio.setMusicVolume(savedMusic);
            audio.setSfxVolume(savedSfx);
        } catch (Exception ignored) {
            // Gunakan volume bawaan AudioManager jika preferences tidak tersedia
        }
    }

    public void persistVolumes() {
        try {
            AudioManager audio = AudioManager.getInstance();
            Preferences prefs = Gdx.app.getPreferences(PREFS);
            prefs.putFloat(PREF_MUSIC_VOL, audio.getMusicVolume());
            prefs.putFloat(PREF_SFX_VOL, audio.getSfxVolume());
            prefs.flush();
        } catch (Exception ignored) {
        }
    }

    public Action render(float delta) {
        if (sfxPreviewCooldown > 0f) {
            sfxPreviewCooldown = Math.max(0f, sfxPreviewCooldown - delta);
        }

        Action inputAction = handleInput();
        if (inputAction == Action.BACK) {
            persistVolumes();
            return Action.BACK;
        }

        AudioManager audio = AudioManager.getInstance();
        float musicVol = audio.getMusicVolume();
        float sfxVol = audio.getSfxVolume();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.setColor(Color.WHITE);

        // 1. Background clean
        batch.draw(background, 0, 0, UiSpace.WIDTH, UiSpace.HEIGHT);

        // 2 & 3 & 4. Render slider MUSIC dan SFX
        drawSlider(MUSIC_CENTER_Y, musicVol);
        drawSlider(SFX_CENTER_Y, sfxVol);

        // Teks persentase volume & petunjuk kembali
        font.setColor(new Color(0.55f, 0.92f, 1f, 1f));
        font.draw(batch, Math.round(musicVol * 100f) + "%", 0f, MUSIC_CENTER_Y - 22f, UiSpace.WIDTH, Align.center, false);
        font.draw(batch, Math.round(sfxVol * 100f) + "%", 0f, SFX_CENTER_Y - 22f, UiSpace.WIDTH, Align.center, false);

        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Klik ikon gear atau tekan ESC untuk kembali", 0f, 34f, UiSpace.WIDTH, Align.center, false);
        font.setColor(Color.WHITE);

        batch.end();
        return Action.NONE;
    }

    private void drawSlider(float centerY, float value) {
        float clamped = MathUtils.clamp(value, 0f, 1f);
        float knobCenterX = KNOB_MIN_X + clamped * (KNOB_MAX_X - KNOB_MIN_X);

        // Layer 2: Track kosong
        float trackY = centerY - (TRACK_H / 2f);
        batch.draw(trackTex, TRACK_X, trackY, TRACK_W, TRACK_H);

        // Layer 3: Fill biru dipotong (crop) dari kiri, bukan di-stretch
        float visibleFillW = MathUtils.clamp(knobCenterX - FILL_X, 0f, FILL_MAX_W);
        if (visibleFillW > 0.5f) {
            float ratio = visibleFillW / FILL_MAX_W;
            int srcCropW = Math.max(1, Math.round(fillTex.getWidth() * ratio));
            fillClipRegion.setRegion(0, 0, srcCropW, fillTex.getHeight());

            float fillY = centerY - (FILL_H / 2f);
            batch.draw(fillClipRegion, FILL_X, fillY, visibleFillW, FILL_H);
        }

        // Layer 4: Knob di pusat knobCenterX
        float knobX = knobCenterX - (KNOB_W / 2f);
        float knobY = centerY - (KNOB_H / 2f);
        batch.draw(knobTex, knobX, knobY, KNOB_W, KNOB_H);
    }

    private Action handleInput() {
        AudioManager audio = AudioManager.getInstance();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            return Action.BACK;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            selectedRow = (selectedRow + 1) % 2;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            adjustSelectedVolume(-0.05f);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            adjustSelectedVolume(0.05f);
        }

        Vector2 p = UiSpace.pointer();

        if (Gdx.input.justTouched()) {
            if (UiSpace.SETTINGS_BUTTON.contains(p)) {
                return Action.BACK;
            }
            if (MUSIC_HIT.contains(p)) {
                dragging = DragTarget.MUSIC;
                selectedRow = 0;
                updateVolumeFromPointerX(p.x, true);
            } else if (SFX_HIT.contains(p)) {
                dragging = DragTarget.SFX;
                selectedRow = 1;
                updateVolumeFromPointerX(p.x, false);
            } else if (MUSIC_MUTE_HIT.contains(p)) {
                audio.setMusicVolume(0f);
                persistVolumes();
            } else if (MUSIC_MAX_HIT.contains(p)) {
                audio.setMusicVolume(1f);
                persistVolumes();
            } else if (SFX_MUTE_HIT.contains(p)) {
                audio.setSfxVolume(0f);
                persistVolumes();
            } else if (SFX_MAX_HIT.contains(p)) {
                audio.setSfxVolume(1f);
                playSfxSample();
                persistVolumes();
            }
        } else if (Gdx.input.isTouched() && dragging != DragTarget.NONE) {
            updateVolumeFromPointerX(p.x, dragging == DragTarget.MUSIC);
        } else if (!Gdx.input.isTouched() && dragging != DragTarget.NONE) {
            dragging = DragTarget.NONE;
            persistVolumes();
        }

        return Action.NONE;
    }

    private void updateVolumeFromPointerX(float pointerX, boolean isMusic) {
        float normalized = MathUtils.clamp((pointerX - KNOB_MIN_X) / (KNOB_MAX_X - KNOB_MIN_X), 0f, 1f);
        AudioManager audio = AudioManager.getInstance();
        if (isMusic) {
            audio.setMusicVolume(normalized);
        } else {
            audio.setSfxVolume(normalized);
            playSfxSample();
        }
    }

    private void adjustSelectedVolume(float deltaVol) {
        AudioManager audio = AudioManager.getInstance();
        if (selectedRow == 0) {
            audio.setMusicVolume(audio.getMusicVolume() + deltaVol);
        } else {
            audio.setSfxVolume(audio.getSfxVolume() + deltaVol);
            playSfxSample();
        }
        persistVolumes();
    }

    private void playSfxSample() {
        if (sfxPreviewCooldown <= 0f) {
            sfxPreviewCooldown = 0.14f;
            AudioManager.getInstance().playSound("pick");
        }
    }

    public void dispose() {
        batch.dispose();
        font.dispose();
        background.dispose();
        trackTex.dispose();
        fillTex.dispose();
        knobTex.dispose();
    }
}
