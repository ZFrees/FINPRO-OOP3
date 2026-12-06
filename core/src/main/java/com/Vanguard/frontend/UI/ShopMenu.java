package com.Vanguard.frontend.UI;

import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.specials.SpecialUpgrade;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Layar sesi belanja: lima tombol special weapon (Shop_Assets). Pilih dengan mouse, tombol 1-5,
 * atau panah atas/bawah + Enter/Spasi. Special weapon yang sudah level 3 tidak bisa dipilih.
 */
public class ShopMenu {
    private static final float ROW_W = 329f;
    private static final float ROW_H = 68f;
    private static final float ROW_GAP = 8f;
    private static final float TOP = 410f;   // sisi atas tombol pertama (koordinat 640x480, y ke atas)

    private static final String[] FILES = {
        "UI/Shop/Button_Rocket.png", "UI/Shop/Button_Missile.png", "UI/Shop/Button_Shield.png",
        "UI/Shop/Button_Time.png", "UI/Shop/Button_Plane.png"
    };

    private final SpriteBatch batch = new SpriteBatch();
    private final OrthographicCamera camera = UiSpace.createCamera();
    private final Texture[] buttons = new Texture[FILES.length];
    private final Texture plate;
    private final BitmapFont titleFont = new BitmapFont();
    private final BitmapFont nameFont = new BitmapFont();
    private final BitmapFont infoFont = new BitmapFont();
    private final GlyphLayout layout = new GlyphLayout();
    private final Rectangle[] rows = new Rectangle[FILES.length];
    private int selected = 0;

    public ShopMenu() {
        for (int i = 0; i < FILES.length; i++) {
            buttons[i] = new Texture(Gdx.files.internal(FILES[i]));
            buttons[i].setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            float x = (UiSpace.WIDTH - ROW_W) / 2f;
            float y = TOP - ROW_H - i * (ROW_H + ROW_GAP);
            rows[i] = new Rectangle(x, y, ROW_W, ROW_H);
        }
        plate = new Texture(Gdx.files.internal("UI/Shop/Plate.png"));
        plate.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        titleFont.getData().setScale(1.5f);
        nameFont.getData().setScale(1.2f);
        infoFont.getData().setScale(1.0f);
    }

    /** Menggambar toko; mengembalikan pilihan player pada frame ini, atau null bila belum memilih. */
    public SpecialUpgrade render(Player player) {
        SpecialUpgrade[] items = SpecialUpgrade.values();
        SpecialUpgrade result = null;

        if (player.isSpecialMaxed(items[selected])) selected = firstOpen(player, items);

        // --- input ---
        Vector2 p = UiSpace.pointer();
        for (int i = 0; i < items.length; i++) {
            if (!player.isSpecialMaxed(items[i]) && rows[i].contains(p)) selected = i;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) selected = step(player, items, +1);
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) selected = step(player, items, -1);
        for (int i = 0; i < items.length; i++) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i) && !player.isSpecialMaxed(items[i])) {
                result = items[i];
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            result = items[selected];
        }
        if (Gdx.input.justTouched()) {
            for (int i = 0; i < items.length; i++) {
                if (!player.isSpecialMaxed(items[i]) && rows[i].contains(p)) result = items[i];
            }
        }

        // --- gambar ---
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        float plateW = 210f, plateH = plateW * 724f / 2172f;
        float plateY = 432f;
        batch.setColor(Color.WHITE);
        batch.draw(plate, (UiSpace.WIDTH - plateW) / 2f, plateY, plateW, plateH);
        titleFont.setColor(0.25f, 0.12f, 0f, 1f);
        drawCentered(titleFont, "TOKO", UiSpace.WIDTH / 2f, plateY + plateH / 2f + 9f);
        infoFont.setColor(Color.WHITE);
        drawCentered(infoFont, "Pilih satu special weapon untuk dinaikkan", UiSpace.WIDTH / 2f, plateY - 6f);

        for (int i = 0; i < items.length; i++) {
            Rectangle r = rows[i];
            boolean maxed = player.isSpecialMaxed(items[i]);
            float b = maxed ? 0.45f : (i == selected ? 1f : 0.82f);
            batch.setColor(b, b, b, 1f);
            batch.draw(buttons[i], r.x, r.y, r.width, r.height);
            batch.setColor(Color.WHITE);

            int lv = player.getSpecialLevel(items[i]);
            float tx = r.x + r.width * 0.22f;
            nameFont.setColor(0.25f, 0.12f, 0f, 1f);
            nameFont.draw(batch, (i + 1) + ". " + items[i].getLabel(), tx, r.y + r.height * 0.70f);
            infoFont.setColor(maxed ? new Color(0.5f, 0.1f, 0.1f, 1f) : new Color(0.25f, 0.12f, 0f, 1f));
            String info = maxed ? "Level " + lv + "  (MAKS)" : "Level " + lv + "  >  Level " + (lv + 1);
            infoFont.draw(batch, info, tx, r.y + r.height * 0.40f);
        }
        batch.setColor(Color.WHITE);
        batch.end();
        return result;
    }

    private void drawCentered(BitmapFont font, String text, float cx, float y) {
        layout.setText(font, text);
        font.draw(batch, text, cx - layout.width / 2f, y);
    }

    private int firstOpen(Player player, SpecialUpgrade[] items) {
        for (int i = 0; i < items.length; i++) if (!player.isSpecialMaxed(items[i])) return i;
        return 0;
    }

    private int step(Player player, SpecialUpgrade[] items, int dir) {
        int i = selected;
        for (int n = 0; n < items.length; n++) {
            i = (i + dir + items.length) % items.length;
            if (!player.isSpecialMaxed(items[i])) return i;
        }
        return selected;
    }

    public void dispose() {
        batch.dispose();
        for (Texture t : buttons) t.dispose();
        plate.dispose();
        titleFont.dispose();
        nameFont.dispose();
        infoFont.dispose();
    }
}
