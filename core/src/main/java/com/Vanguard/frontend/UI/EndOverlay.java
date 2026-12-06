package com.Vanguard.frontend.UI;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/** Lapisan "GAME OVER" / "STAGE CLEAR" beserta skor akhir, digambar di atas layar permainan. */
public class EndOverlay {

    private final SpriteBatch batch = new SpriteBatch();
    private final OrthographicCamera camera = UiSpace.createCamera();
    private final BitmapFont titleFont = new BitmapFont();
    private final BitmapFont textFont = new BitmapFont();
    private final Texture pixel = UiSpace.createPixel();

    public EndOverlay() {
        titleFont.getData().setScale(3f);
    }

    public void render(String title, Color titleColor, long score, String scoreStatus) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.setColor(0f, 0f, 0f, 0.6f);
        batch.draw(pixel, 0, 0, UiSpace.WIDTH, UiSpace.HEIGHT);
        batch.setColor(Color.WHITE);

        titleFont.setColor(titleColor);
        titleFont.draw(batch, title, 0, 300f, UiSpace.WIDTH, Align.center, false);
        textFont.draw(batch, "SKOR: " + score, 0, 230f, UiSpace.WIDTH, Align.center, false);
        textFont.draw(batch, scoreStatus, 0, 205f, UiSpace.WIDTH, Align.center, false);
        textFont.draw(batch, "Klik atau tekan Enter untuk kembali ke menu", 0, 150f, UiSpace.WIDTH, Align.center, false);
        batch.end();
    }

    public void dispose() {
        batch.dispose();
        titleFont.dispose();
        textFont.dispose();
        pixel.dispose();
    }
}
