package com.Vanguard.frontend.Manager;
import java.util.ArrayList;
import java.util.List;

public class GameSaveData {

    public int saveVersion = 1;

    // Player data
    public int playerHp;
    public int playerPower;
    public int playerScore;

    public float playerX;
    public float playerY;

    public int playerWeapon;
    public int specialIndex;

    // Enemy data
    public List<EnemySaveData> enemies = new ArrayList<>();

    // Item data
    public List<ItemSaveData> items = new ArrayList<>();

    // Bullet data
    public List<BulletSaveData> bullets = new ArrayList<>();

    public GameSaveData() {
    }

    public static class EnemySaveData {

        public String type;
        public String name;

        public float x;
        public float y;

        public int hp;
        public int maxHp;

        public long scoreValue;

        public float shootTimer;
        public float shootDelay;
        public float shootInterval;

        public int maxShots;
        public int shotsFired;

        public EnemySaveData() {
        }
    }

    public static class ItemSaveData {

        public String type;

        public float x;
        public float y;

        public float width;
        public float height;

        public float speed;
        public float vx;
        public float vy;

        public float duration;

        public boolean collected;

        public ItemSaveData() {
        }
    }

    public static class BulletSaveData {

        public float x;
        public float y;

        public float speed;
        public float angle;

        public int damage;

        public boolean playerBullet;

        public String type;

        public BulletSaveData() {
        }
    }
}
