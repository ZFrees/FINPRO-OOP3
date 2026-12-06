package com.Vanguard.frontend.UI;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

/**
 * Menu pause (Pause.png): Resume, Save Game, Exit (kembali ke menu utama tanpa menyimpan),
 * dan ikon Settings.
 */
public class PauseMenu {

    public enum Action { NONE, RESUME, SAVE, EXIT, SETTINGS }

    private final SpriteBatch batch = new SpriteBatch();
    private final OrthographicCamera camera = UiSpace.createCamera();
    private final Texture background = new Texture(Gdx.files.internal("UI/Pause.png"));
    private final Texture pixel = UiSpace.createPixel();

    public Action render() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(background, 0, 0, UiSpace.WIDTH, UiSpace.HEIGHT);

        if (SettingsMenu.DEBUG_HITBOXES) {
            batch.setColor(1f, 0f, 0f, 0.35f);
            batch.draw(
                pixel,
                SettingsMenu.PAUSE_MENU_ICON.x,
                SettingsMenu.PAUSE_MENU_ICON.y,
                SettingsMenu.PAUSE_MENU_ICON.width,
                SettingsMenu.PAUSE_MENU_ICON.height
            );
            batch.setColor(Color.WHITE);
        }

        batch.end();

        if (Gdx.input.justTouched()) {
            Vector2 p = UiSpace.pointer();
            if (UiSpace.BUTTON_1.contains(p)) return Action.RESUME;
            if (UiSpace.BUTTON_2.contains(p)) return Action.SAVE;
            if (UiSpace.BUTTON_3.contains(p)) return Action.EXIT;
            if (SettingsMenu.PAUSE_MENU_ICON.contains(p)) return Action.SETTINGS;
            if (UiSpace.SETTINGS_BUTTON.contains(p)) return Action.SETTINGS;
        }
        return Action.NONE;
    }

    public void dispose() {
        batch.dispose();
        background.dispose();
        pixel.dispose();
    }
}
