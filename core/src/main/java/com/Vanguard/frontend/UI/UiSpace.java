package com.Vanguard.frontend.UI;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Ruang koordinat tetap 640x480 (y ke atas) untuk semua layar UI (menu, pause, settings, game over),
 * apa pun ukuran jendelanya.
 */
final class UiSpace {
    static final float WIDTH = 640f;
    static final float HEIGHT = 480f;

    // Tombol 1-3 pada Menu_Utama.png dan Pause.png berada di posisi yang sama.
    static final Rectangle BUTTON_1 = new Rectangle(240f, 262f, 160f, 54f);   // Start / Resume
    static final Rectangle BUTTON_2 = new Rectangle(240f, 197f, 160f, 54f);   // Load / Save
    static final Rectangle BUTTON_3 = new Rectangle(240f, 133f, 160f, 54f);   // Exit

    // Tombol ikon gerigi (Settings / Back) di pojok kiri bawah Menu_Utama, Pause, & Settings
    static final Rectangle SETTINGS_BUTTON = new Rectangle(5f, 8f, 58f, 68f);

    private static final Vector2 TMP = new Vector2();

    private UiSpace() {
    }

    static OrthographicCamera createCamera() {
        OrthographicCamera camera = new OrthographicCamera();
        camera.setToOrtho(false, WIDTH, HEIGHT);
        return camera;
    }

    /** Posisi mouse/sentuh saat ini dalam koordinat 640x480. */
    static Vector2 pointer() {
        float w = Math.max(1, Gdx.graphics.getWidth());
        float h = Math.max(1, Gdx.graphics.getHeight());
        return TMP.set(Gdx.input.getX() * WIDTH / w, (h - Gdx.input.getY()) * HEIGHT / h);
    }

    /** Tekstur 1x1 putih untuk menggambar kotak berwarna dengan SpriteBatch. */
    static Texture createPixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }
}
