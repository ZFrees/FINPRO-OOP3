package com.Vanguard.frontend.objects.enemies;

import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.patterns.itemStrategy.FloatingBobbingMovement;
import com.Vanguard.frontend.systems.AssetManager;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

public class ItemBox extends Enemy {
    private final FloatingBobbingMovement bobbingMovement;
    private final boolean isMissileBoxM;

    public ItemBox(float x, float y, boolean isMissileBoxM) {
        super(x, y, 28f, 28f, null, null, isMissileBoxM ? "BoxM" : "BoxS", 180, 250L);   // HP skala Djito (x10 dari 18)
        this.isMissileBoxM = isMissileBoxM;
        this.collidable = false;
        this.damageable = true;
        this.bobbingMovement = new FloatingBobbingMovement(38f, 14f, 3.2f);

        // Drop salah satu antara item_m_bullet (MISSILE_SEAL) atau item_h_bullet (MISSILE_HOMING)
        this.itemDrop = MathUtils.randomBoolean() ? ItemType.MISSILE_SEAL : ItemType.MISSILE_HOMING;

        String key = isMissileBoxM ? "item_box_m" : "item_box_s";
        TextureRegion region = AssetManager.getInstance().getTextureRegion(key);
        if (region == null) {
            region = AssetManager.getInstance().getTextureRegion("item_generic");   // fallback aset lama
        }
        if (region != null) {
            setSprite(region);
            setWidth(region.getRegionWidth());
            setHeight(region.getRegionHeight());
        }
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (!isDestroyed()) {
            bobbingMovement.move(this, delta);
        }
    }

    public boolean isMissileBoxM() {
        return isMissileBoxM;
    }
}
