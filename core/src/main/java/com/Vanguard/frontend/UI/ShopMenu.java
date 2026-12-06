package com.Vanguard.frontend.UI;

import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.specials.SpecialUpgrade;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import java.util.EnumMap;
import java.util.Map;

/**
 * Menu sesi belanja: lima tombol special weapon (klik, atau tombol 1-5). Special yang sudah level 3
 * tampak redup, bertuliskan MAX, dan tidak bisa dipilih.
 */
public class ShopMenu {
    private static final float BAR_W = 340f;
    private static final float BAR_H = 70f;
    private static final float GAP = 8f;
    private static final float TOP = 410f;   // sisi atas tombol pertama (koordinat 640x480, y ke atas)

    private final SpriteBatch batch = new SpriteBatch();
    private final OrthographicCamera camera = UiSpace.createCamera();
    private final BitmapFont titleFont = new BitmapFont();
    private final BitmapFont textFont = new BitmapFont();
    private final BitmapFont labelFont = new BitmapFont();
    private final Texture pixel = UiSpace.createPixel();
    private final Map<SpecialUpgrade, Texture> buttons = new EnumMap<>(SpecialUpgrade.class);
    private final Rectangle[] bounds = new Rectangle[SpecialUpgrade.values().length];

    public ShopMenu() {
        titleFont.getData().setScale(2.4f);
        labelFont.getData().setScale(1.25f);
        float x = (UiSpace.WIDTH - BAR_W) / 2f;
        for (SpecialUpgrade u : SpecialUpgrade.values()) {
            String path = "UI/Shop/" + u.getButtonAsset() + ".png";
            if (Gdx.files.internal(path).exists()) {
                Texture t = new Texture(Gdx.files.internal(path));
                t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                buttons.put(u, t);
            }
            bounds[u.ordinal()] = new Rectangle(x, TOP - BAR_H - u.ordinal() * (BAR_H + GAP), BAR_W, BAR_H);
        }
    }

    /** Menggambar menu; mengembalikan special yang dipilih pada frame ini, atau null. */
    public SpecialUpgrade render(Player player) {
        batch.setProjectionMatrix(camera.combined);
        Vector2 pointer = UiSpace.pointer();
        boolean click = Gdx.input.justTouched();
        SpecialUpgrade picked = null;

        batch.begin();
        titleFont.setColor(Color.GOLD);
        titleFont.draw(batch, "SESI BELANJA", 0, 462f, UiSpace.WIDTH, Align.center, false);
        textFont.setColor(Color.WHITE);
        textFont.draw(batch, "Pilih satu special weapon untuk ditingkatkan", 0, 44f, UiSpace.WIDTH, Align.center, false);

        for (SpecialUpgrade u : SpecialUpgrade.values()) {
            Rectangle r = bounds[u.ordinal()];
            int level = player.getSpecialLevel(u);
            boolean maxed = level >= SpecialUpgrade.MAX_LEVEL;
            boolean hover = !maxed && r.contains(pointer.x, pointer.y);

            float shade = maxed ? 0.35f : (hover ? 1f : 0.82f);
            batch.setColor(shade, shade, shade, maxed ? 0.7f : 1f);
            Texture tex = buttons.get(u);
            if (tex != null) {
                batch.draw(tex, r.x, r.y, r.width, r.height);
            } else {
                batch.draw(pixel, r.x, r.y, r.width, r.height);   // cadangan bila aset tidak ada
            }
            batch.setColor(Color.WHITE);

            labelFont.setColor(maxed ? Color.LIGHT_GRAY : Color.WHITE);
            labelFont.draw(batch, (u.ordinal() + 1) + ". " + u.getLabel(), r.x + 66f, r.y + r.height - 14f);
            textFont.setColor(maxed ? Color.LIGHT_GRAY : Color.WHITE);
            String status = maxed ? "Lv " + level + "  MAX" : "Lv " + level + "  >  Lv " + (level + 1);
            textFont.draw(batch, status, r.x + 66f, r.y + 28f);

            if (picked == null && !maxed
                && (click && r.contains(pointer.x, pointer.y) || Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + u.ordinal()))) {
                picked = u;
            }
        }
        batch.end();
        return picked;
    }

    public void dispose() {
        batch.dispose();
        titleFont.dispose();
        textFont.dispose();
        labelFont.dispose();
        pixel.dispose();
        for (Texture t : buttons.values()) t.dispose();
    }
}
