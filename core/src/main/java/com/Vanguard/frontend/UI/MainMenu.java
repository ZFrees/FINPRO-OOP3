package com.Vanguard.frontend.UI;

import com.Vanguard.frontend.systems.ScoreApi;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

/**
 * Menu utama (Menu_Utama.jpg): Start Game, Load Game, Exit Game, ikon Settings,
 * papan skor online (Top 5), dan kolom nama pemain yang dipakai saat skor dikirim ke leaderboard.
 */
public class MainMenu {

    public enum Action { NONE, START, LOAD, EXIT, SETTINGS }

    private static final int MAX_NAME_LENGTH = 20;
    private static final String PREFS = "GalacticVanguard";
    private static final String PREF_NAME = "playerName";

    private final ScoreApi scoreApi;
    private final SpriteBatch batch = new SpriteBatch();
    private final OrthographicCamera camera = UiSpace.createCamera();
    private final BitmapFont font = new BitmapFont();
    private final Texture background = new Texture(Gdx.files.internal("UI/Menu_Utama.png"));
    private final Texture pixel = UiSpace.createPixel();

    private final StringBuilder playerName = new StringBuilder();
    private String message = "";
    private float messageTimer = 0f;
    private float caretTimer = 0f;

    public MainMenu(ScoreApi scoreApi) {
        this.scoreApi = scoreApi;
        String saved = "Player";
        try {
            saved = Gdx.app.getPreferences(PREFS).getString(PREF_NAME, "Player");
        } catch (Exception ignored) {
            // preferensi tidak terbaca -> pakai nama bawaan
        }
        playerName.append(saved);
    }

    /** Nama untuk leaderboard; tidak pernah kosong. */
    public String getPlayerName() {
        String name = playerName.toString().trim();
        return name.isEmpty() ? "Player" : name;
    }

    public void showMessage(String text) {
        message = text;
        messageTimer = 3f;
    }

    /** Dipanggil dari InputProcessor.keyTyped saat layar menu aktif. */
    public void onCharTyped(char c) {
        if (c == '\b') {
            if (playerName.length() > 0) playerName.deleteCharAt(playerName.length() - 1);
        } else if (playerName.length() < MAX_NAME_LENGTH
            && (Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-')
            && c < 127) {
            playerName.append(c);
        }
    }

    /** Menyimpan nama ke preferensi; dipanggil saat keluar dari menu. */
    public void persistName() {
        try {
            Preferences prefs = Gdx.app.getPreferences(PREFS);
            prefs.putString(PREF_NAME, getPlayerName());
            prefs.flush();
        } catch (Exception ignored) {
            // gagal menyimpan nama bukan masalah fatal
        }
    }

    public Action render(float delta) {
        caretTimer += delta;
        if (messageTimer > 0f) messageTimer -= delta;

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(background, 0, 0, UiSpace.WIDTH, UiSpace.HEIGHT);
        drawLeaderboard();
        drawNameField();
        drawDebugHitbox(SettingsMenu.MAIN_MENU_ICON);
        if (messageTimer > 0f && !message.isEmpty()) {
            font.setColor(Color.YELLOW);
            font.draw(batch, message, 0, 100f, UiSpace.WIDTH, com.badlogic.gdx.utils.Align.center, false);
            font.setColor(Color.WHITE);
        }
        batch.end();

        if (Gdx.input.justTouched()) {
            Vector2 p = UiSpace.pointer();
            if (UiSpace.BUTTON_1.contains(p)) return Action.START;
            if (UiSpace.BUTTON_2.contains(p)) return Action.LOAD;
            if (UiSpace.BUTTON_3.contains(p)) return Action.EXIT;
            if (SettingsMenu.MAIN_MENU_ICON.contains(p)) return Action.SETTINGS;
        }
        return Action.NONE;
    }

    private void drawDebugHitbox(Rectangle r) {
        if (!SettingsMenu.DEBUG_HITBOXES) return;
        batch.setColor(1f, 0f, 0f, 0.35f);
        batch.draw(pixel, r.x, r.y, r.width, r.height);
        batch.setColor(Color.WHITE);
    }

    private void drawLeaderboard() {
        float x = 20f;
        float y = UiSpace.HEIGHT - 20f;

        font.draw(batch, "TOP SKOR", x, y);
        y -= 25f;

        String status = scoreApi.getStatus();
        if (!status.isEmpty()) {
            font.draw(batch, status, x, y);
            return;
        }

        List<ScoreApi.Entry> entries = scoreApi.getLeaderboard();
        for (int i = 0; i < entries.size(); i++) {
            ScoreApi.Entry entry = entries.get(i);
            font.draw(batch, (i + 1) + ". " + entry.name + "  " + entry.score, x, y);
            y -= 20f;
        }
    }

    private void drawNameField() {
        float boxX = 440f;
        float boxY = UiSpace.HEIGHT - 55f;
        float boxW = 180f;
        float boxH = 26f;

        font.draw(batch, "NAMA PEMAIN", boxX, UiSpace.HEIGHT - 20f);

        batch.setColor(0f, 0f, 0f, 0.65f);
        batch.draw(pixel, boxX, boxY, boxW, boxH);
        batch.setColor(0.3f, 0.8f, 1f, 1f);
        batch.draw(pixel, boxX, boxY, boxW, 1f);
        batch.draw(pixel, boxX, boxY + boxH - 1f, boxW, 1f);
        batch.draw(pixel, boxX, boxY, 1f, boxH);
        batch.draw(pixel, boxX + boxW - 1f, boxY, 1f, boxH);
        batch.setColor(Color.WHITE);

        String shown = playerName.toString() + ((int) (caretTimer * 2f) % 2 == 0 ? "_" : "");
        font.draw(batch, shown, boxX + 6f, boxY + boxH - 7f);
    }

    public void dispose() {
        batch.dispose();
        font.dispose();
        background.dispose();
        pixel.dispose();
    }
}
