package com.Vanguard.frontend.systems;

import com.Vanguard.frontend.objects.GameObject;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.bosses.Boss;
import com.Vanguard.frontend.objects.bullets.Bullet;
import com.Vanguard.frontend.objects.enemies.Enemy;
import com.Vanguard.frontend.objects.enemies.ItemBox;
import com.Vanguard.frontend.objects.items.Item;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.specials.Shield;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;

import java.util.ArrayList;
import java.util.List;

public class CollisionReferee {
    private int defeatCounter = 0;

    public void resolveCollisions(Player player, List<GameObject> entities, BulletManager bulletManager) {
        if (player == null || entities == null || bulletManager == null) return;

        List<GameObject> newDrops = new ArrayList<>();

        // 0. Shield Level 3 (Parry): pantulkan peluru musuh yang menyentuh shield ke musuh aktif
        Shield activeShield = player.getActiveShield();
        if (activeShield != null && activeShield.canParry()) {
            activeShield.handleParryCollisions(entities, bulletManager, newDrops);
        }

        // 1. Konversi peluru musuh aktif menjadi item_points jika Shield (non-parry) atau Slow Motion aktif
        if (player.canConvertEnemyBulletsToPoints() && !bulletManager.getActiveEnemyBullets().isEmpty()) {
            List<Bullet> enemyBulletsSnapshot = new ArrayList<>(bulletManager.getActiveEnemyBullets());
            for (Bullet enemyBullet : enemyBulletsSnapshot) {
                if (!enemyBullet.isDestroyed()) {
                    Item pointItem = ObjectFactory.createItem(enemyBullet.getX(), enemyBullet.getY(), ItemType.POINTS);
                    newDrops.add(pointItem);
                    enemyBullet.destroy();
                }
            }
        }

        // 2. Evaluasi bullet & missiles Pemain vs Musuh / ItemBox
        List<Bullet> playerBulletsSnapshot = new ArrayList<>(bulletManager.getActivePlayerBullets());
        for (Bullet bullet : playerBulletsSnapshot) {
            if (bullet.isDestroyed()) continue;

            for (GameObject entity : entities) {
                if (entity instanceof Enemy enemy && !enemy.isDestroyed() && !enemy.isSummoning()) {
                    if (Intersector.overlapConvexPolygons(bullet.getShotHitbox(), enemy.getShotHitbox())) {
                        bulletManager.explode(bullet);
                        if (enemy.isDamageable()) {
                            boolean defeated = enemy.takeDamage(bullet.getDamage());
                            if (defeated) {
                                player.addScore(enemy.getScoreValue());
                                ItemType dropType = determineDropType(enemy);
                                if (dropType != null) {
                                    Item drop = ObjectFactory.createItem(enemy.getX(), enemy.getY(), dropType);
                                    newDrops.add(drop);
                                }
                            }
                        }
                        break;
                    }
                }
            }
        }

        // 3. Evaluasi bullet Musuh vs Pemain (Core Hit vs Graze Hit)
        List<Bullet> enemyBulletsSnapshot = new ArrayList<>(bulletManager.getActiveEnemyBullets());
        for (Bullet bullet : enemyBulletsSnapshot) {
            if (bullet.isDestroyed()) continue;

            if (!player.isDestroyed()) {
                if (Intersector.overlapConvexPolygons(bullet.getCoreHitbox(), player.getCoreHitBox())) {
                    bulletManager.explode(bullet);
                    player.takeDamage(Player.bulletDamageToHp(bullet.getDamage()), bulletManager, newDrops);
                    break;
                } else if (!bullet.hasBeenGrazed()
                    && Intersector.overlapConvexPolygons(bullet.getCoreHitbox(), player.getGrazeHitbox())) {
                    bullet.setGrazed(true);
                    player.addGraze();
                }
            }
        }

        // 4. Evaluasi Pemain vs Item dan Kontak Fisik Musuh
        for (GameObject entity : entities) {
            if (entity.isDestroyed()) continue;

            if (entity instanceof Item item) {
                ItemType type = item.getItemType();
                // Jika kuota ability (maks 3) sudah penuh, item POWERUP tidak dapat diambil
                if ((type == ItemType.POWERUP || type == ItemType.POWERUPS) && !player.canPickPowerUp()) {
                    continue;
                }
                if (Intersector.overlapConvexPolygons(item.getCoreHitbox(), player.getCoreHitBox())
                    || Intersector.overlapConvexPolygons(item.getCoreHitbox(), player.getGrazeHitbox())) {
                    player.collectItem(item);
                }
            }

            if (entity instanceof Enemy enemy && enemy.isCollidable() && !enemy.isSummoning() && !player.isDestroyed()) {
                if (Intersector.overlapConvexPolygons(player.getCoreHitBox(), enemy.getCoreHitbox())) {
                    if (enemy.handleCCD()) {
                        player.takeDamage(Player.contactDamageToHp(enemy.getDamage()), bulletManager, newDrops);
                    }
                }
            }
        }

        entities.addAll(newDrops);
    }

    private ItemType determineDropType(Enemy enemy) {
        if (enemy.getItemDrop() != null) {
            return enemy.getItemDrop();
        }
        if (enemy instanceof ItemBox) {
            return MathUtils.randomBoolean() ? ItemType.MISSILE_SEAL : ItemType.MISSILE_HOMING;
        }

        defeatCounter++;
        boolean isSmallEnemy = !(enemy instanceof Boss);

        if (defeatCounter % 25 == 0) {
            return ItemType.FAIRY;
        }
        if (defeatCounter % 4 == 0) {
            return ItemType.POWERUP;
        }
        if (isSmallEnemy && defeatCounter % 2 == 0) {
            return MathUtils.randomBoolean() ? ItemType.BULLET_VULCAN : ItemType.MISSILE_HOMING;
        }
        return null;
    }
}
