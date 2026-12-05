package com.Vanguard.frontend.UI;

import com.Vanguard.frontend.systems.AudioManager;
import com.Vanguard.frontend.systems.Slider;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Halaman pengaturan audio: slider Musik dan Efek Suara.
 * Nilainya langsung dipakai {@link AudioManager} dan disimpan lewat Preferences
 * (nama preferensi yang sama dengan nama pemain di MainMenu).
 */
public class SettingsMenu {

    public enum Action { NONE, BACK }

    // ====== SESUAIKAN DENGAN ASET ======

    /** Tampilkan kotak merah transparan di area klik. Ubah ke false kalau posisi sudah pas. */
    public static final boolean DEBUG_HITBOXES = false;

    /** Area klik ikon gerigi di menu utama (pojok kiri bawah, sesuaikan kalau meleset). */
    public static final Rectangle MAIN_MENU_ICON =
        new Rectangle(6f, 16f, 56f, 58f);

    /** Area klik ikon gerigi di menu pause (pojok kiri bawah). */
    public static final Rectangle PAUSE_MENU_ICON =
        new Rectangle(6f, 16f, 56f, 58f);

    /** Nama file aset (di folder assets/). Kalau tidak ada, halaman memakai tampilan cadangan. */
    private static final String BACKGROUND_FILE = "UI/Settings.png";
    private static final String KNOB_FILE = "UI/slider_knob.png";

    private static final float SLIDER_X = 220f;
    private static final float SLIDER_WIDTH = 200f;
    private static final float SLIDER_HEIGHT = 14f;
    private static final float MUSIC_SLIDER_Y = 290f;
    private static final float SFX_SLIDER_Y = 220f;

    private final Rectangle backButton = new Rectangle(20f, 20f, 120f, 44f);

    // ====================================

    private static final String PREFS = "GalacticVanguard";
    private static final String KEY_MUSIC = "musicVolume";
    private static final String KEY_SFX = "sfxVolume";

    private final SpriteBatch batch = new SpriteBatch();
    private final OrthographicCamera camera = UiSpace.createCamera();
    private final BitmapFont font = new BitmapFont();
    private final Texture pixel = UiSpace.createPixel();
    private final Texture background;
    private final Texture knob;

    private final Slider musicSlider;
    private final Slider sfxSlider;

    public SettingsMenu() {
        AudioManager audio = AudioManager.getInstance();

        // Terapkan volume yang tersimpan (kalau ada) ke AudioManager
        try {
            Preferences prefs = Gdx.app.getPreferences(PREFS);
            audio.setMusicVolume(prefs.getFloat(KEY_MUSIC, audio.getMusicVolume()));
            audio.setSfxVolume(prefs.getFloat(KEY_SFX, audio.getSfxVolume()));
        } catch (Exception ignored) {
            // preferensi tidak terbaca -> pakai volume bawaan AudioManager
        }

        background = loadOptionalTexture(BACKGROUND_FILE);
        knob = loadOptionalTexture(KNOB_FILE);

        musicSlider = new Slider(
            SLIDER_X, MUSIC_SLIDER_Y, SLIDER_WIDTH, SLIDER_HEIGHT, audio.getMusicVolume()
        );
        sfxSlider = new Slider(
            SLIDER_X, SFX_SLIDER_Y, SLIDER_WIDTH, SLIDER_HEIGHT, audio.getSfxVolume()
        );

        // Kalau gambar settings tidak ada, track slider digambar manual
        musicSlider.setDrawTrack(background == null);
        sfxSlider.setDrawTrack(background == null);
    }

    /** Dipanggil setiap halaman ini dibuka, supaya slider mengikuti volume saat ini. */
    public void open() {
        AudioManager audio = AudioManager.getInstance();
        musicSlider.setValue(audio.getMusicVolume());
        sfxSlider.setValue(audio.getSfxVolume());
    }

    public Action render() {
        AudioManager audio = AudioManager.getInstance();

        Vector2 p = UiSpace.pointer();
        boolean pressed = Gdx.input.isTouched();
        boolean justPressed = Gdx.input.justTouched();

        boolean wasMusicDragging = musicSlider.isDragging();
        boolean wasSfxDragging = sfxSlider.isDragging();

        musicSlider.update(p.x, p.y, pressed, justPressed);
        sfxSlider.update(p.x, p.y, pressed, justPressed);

        audio.setMusicVolume(musicSlider.getValue());
        audio.setSfxVolume(sfxSlider.getValue());

        // Saat slider dilepas: simpan, dan untuk SFX putar contoh bunyi supaya terdengar
        if (wasMusicDragging && !musicSlider.isDragging()) {
            save();
        }
        if (wasSfxDragging && !sfxSlider.isDragging()) {
            audio.playSound(AudioManager.SFX_PLAYER_SHOOT);
            save();
        }

        draw();

        boolean backClicked = justPressed && backButton.contains(p);
        if (backClicked || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            save();
            return Action.BACK;
        }
        return Action.NONE;
    }

    private void draw() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.setColor(Color.WHITE);

        if (background != null) {
            batch.draw(background, 0, 0, UiSpace.WIDTH, UiSpace.HEIGHT);
        } else {
            // Tampilan cadangan kalau gambar settings belum ada
            batch.setColor(0.08f, 0.08f, 0.15f, 1f);
            batch.draw(pixel, 0, 0, UiSpace.WIDTH, UiSpace.HEIGHT);
            batch.setColor(Color.WHITE);

            font.draw(batch, "PENGATURAN", UiSpace.WIDTH / 2f - 40f, UiSpace.HEIGHT - 80f);
            font.draw(batch, "Musik", SLIDER_X, MUSIC_SLIDER_Y + 40f);
            font.draw(batch, "Efek Suara", SLIDER_X, SFX_SLIDER_Y + 40f);
            font.draw(batch, "Kembali", backButton.x + 30f, backButton.y + 28f);
        }

        musicSlider.draw(batch, knob, pixel);
        sfxSlider.draw(batch, knob, pixel);

        font.draw(
            batch,
            Math.round(musicSlider.getValue() * 100) + "%",
            SLIDER_X + SLIDER_WIDTH + 20f,
            MUSIC_SLIDER_Y + SLIDER_HEIGHT
        );
        font.draw(
            batch,
            Math.round(sfxSlider.getValue() * 100) + "%",
            SLIDER_X + SLIDER_WIDTH + 20f,
            SFX_SLIDER_Y + SLIDER_HEIGHT
        );

        if (DEBUG_HITBOXES) {
            batch.setColor(1f, 0f, 0f, 0.35f);
            batch.draw(pixel, backButton.x, backButton.y, backButton.width, backButton.height);
            batch.setColor(Color.WHITE);
        }

        batch.end();
    }

    private void save() {
        try {
            AudioManager audio = AudioManager.getInstance();
            Preferences prefs = Gdx.app.getPreferences(PREFS);
            prefs.putFloat(KEY_MUSIC, audio.getMusicVolume());
            prefs.putFloat(KEY_SFX, audio.getSfxVolume());
            prefs.flush();
        } catch (Exception ignored) {
            // gagal menyimpan volume bukan masalah fatal
        }
    }

    private static Texture loadOptionalTexture(String fileName) {
        if (Gdx.files.internal(fileName).exists()) {
            return new Texture(Gdx.files.internal(fileName));
        }
        Gdx.app.log("SettingsMenu", "Aset tidak ditemukan: " + fileName);
        return null;
    }

    public void dispose() {
        batch.dispose();
        font.dispose();
        pixel.dispose();
        if (background != null) background.dispose();
        if (knob != null) knob.dispose();
    }
}
