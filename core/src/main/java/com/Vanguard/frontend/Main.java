package com.Vanguard.frontend;

import com.Vanguard.frontend.UI.*;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.items.ItemType;
import com.Vanguard.frontend.objects.specials.SpecialUpgrade;
import com.Vanguard.frontend.systems.AssetManager;
import com.Vanguard.frontend.systems.AudioManager;
import com.Vanguard.frontend.systems.GameSaveData;
import com.Vanguard.frontend.systems.ObjectFactory;
import com.Vanguard.frontend.systems.SaveManager;
import com.Vanguard.frontend.systems.ScoreApi;
import com.Vanguard.frontend.systems.StageFacade;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * Alur layar: MENU <-> SETTINGS, PLAYING <-> PAUSED <-> SETTINGS, lalu ENDED -> MENU.
 */
public class Main extends ApplicationAdapter {

    private enum Phase { MENU, PLAYING, PAUSED, SETTINGS, ENDED }

    /** Jeda minimal sebelum layar akhir bisa dilewati dengan klik / Enter. */
    private static final float END_SKIP_DELAY = 1f;
    /** Layar akhir otomatis kembali ke menu setelah waktu ini. */
    private static final float END_AUTO_DELAY = 4f;

    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private StageFacade stage;

    private MainMenu menu;
    private PauseMenu pauseMenu;
    private SettingsMenu settingsMenu;
    private GameplayHud gameplayHud;
    private EndOverlay endOverlay;
    private ShopMenu shopMenu;
    private ScoreApi scoreApi;

    private Phase phase = Phase.MENU;
    private Phase previousPhase = Phase.MENU;
    private float endTimer = 0f;
    private boolean endedByClear = false;
    private boolean scoreSubmitted = false;
    private long finalScore = 0L;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        AssetManager.getInstance().init();
        AudioManager.getInstance().init();

        scoreApi = new ScoreApi();
        scoreApi.refreshLeaderboard();

        menu = new MainMenu(scoreApi);
        pauseMenu = new PauseMenu();
        settingsMenu = new SettingsMenu();
        gameplayHud = new GameplayHud();
        endOverlay = new EndOverlay();
        shopMenu = new ShopMenu();

        // Hanya untuk mengetik nama pemain di menu utama.
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (phase == Phase.MENU) {
                    menu.onCharTyped(character);
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void render() {
        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        float delta = Gdx.graphics.getDeltaTime();

        switch (phase) {
            case MENU -> updateMenu(delta);
            case PLAYING -> updatePlaying(delta);
            case PAUSED -> updatePaused();
            case SETTINGS -> updateSettings(delta);
            case ENDED -> updateEnded(delta);
        }
    }

    // ====================================================
    // MENU & SETTINGS
    // ====================================================

    private void updateMenu(float delta) {
        switch (menu.render(delta)) {
            case START -> {
                menu.persistName();
                startNewGame();
            }
            case LOAD -> {
                menu.persistName();
                loadSavedGame();
            }
            case SETTINGS -> openSettings(Phase.MENU);
            case EXIT -> {
                menu.persistName();
                Gdx.app.exit();
            }
            case NONE -> { }
        }
    }

    private void openSettings(Phase returnTarget) {
        this.previousPhase = returnTarget;
        this.phase = Phase.SETTINGS;
    }

    private void updateSettings(float delta) {
        if (settingsMenu.render(delta) == SettingsMenu.Action.BACK) {
            phase = previousPhase;
        }
    }

    private void startNewGame() {
        stage = new StageFacade();

        // Spawn contoh awal di layar
        stage.spawnItem(220f, 410f, ItemType.BULLET_VULCAN);
        stage.spawnItemBox(340f, 420f, true);

        gameplayHud.reset();
        stage.getPlayer().registerObserver(gameplayHud);

        beginPlaying();
    }

    private void loadSavedGame() {
        GameSaveData data = SaveManager.getInstance().loadGame();
        if (data == null) {
            menu.showMessage("Belum ada save game.");
            return;
        }
        stage = new StageFacade();
        stage.restoreFromSaveData(data);

        gameplayHud.reset();
        stage.getPlayer().registerObserver(gameplayHud);

        beginPlaying();
    }

    private void beginPlaying() {
        scoreSubmitted = false;
        endTimer = 0f;
        phase = Phase.PLAYING;
        AudioManager.getInstance().restartBackgroundMusic();
    }

    private void resumePlaying() {
        phase = Phase.PLAYING;
        AudioManager.getInstance().playBackgroundMusic();
    }

    private void returnToMenu(boolean refreshLeaderboard) {
        stage = null;
        phase = Phase.MENU;
        AudioManager.getInstance().stopBackgroundMusic();
        if (refreshLeaderboard) {
            scoreApi.refreshLeaderboard();
        }
    }

    // ====================================================
    // PLAYING
    // ====================================================

    private void updatePlaying(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            phase = Phase.PAUSED;
            AudioManager.getInstance().pauseBackgroundMusic();
            return;
        }

        if (!stage.isShopping()) handleDebugKeys();

        stage.update(delta);
        stage.render(batch, shapeRenderer);

        gameplayHud.update(delta, stage.getPlayer());
        gameplayHud.render(stage.getPlayer());

        // Sesi belanja: latar sudah gelap, player memilih satu special weapon untuk ditingkatkan.
        if (stage.isShopOpen()) {
            SpecialUpgrade picked = shopMenu.render(stage.getPlayer());
            if (picked != null) stage.completeShop(picked);
        }

        if (stage.isGameOver() || stage.isStageClear()) {
            endGame();
        }
    }

    /** Tombol uji dari branch merged. */
    private void handleDebugKeys() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            stage.getPlayer().setPower(stage.getPlayer().getPower() + 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            stage.getPlayer().setPower(stage.getPlayer().getPower() - 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            stage.getPlayer().switchWeapon();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) {
            stage.getPlayer().switchSpecial();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            stage.getWaveManager().spawnFighterAtRandomTop();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            stage.getWaveManager().spawnBouncerAtTopCorner();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.U)) stage.getWaveManager().spawnInterceptorAtRandomTop();
        if (Gdx.input.isKeyJustPressed(Input.Keys.G)) stage.getWaveManager().spawnGunshipAtRandomTop();
        if (Gdx.input.isKeyJustPressed(Input.Keys.T)) stage.getWaveManager().spawnTankAtRandomTop();
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) stage.getWaveManager().spawnCruiserAtRandomTop();
        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            stage.getWaveManager().spawnHomerAtRandomTop();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            stage.getWaveManager().spawnBunkerAtRandomTop();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.O)) {
            stage.getWaveManager().spawnOverlord();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            stage.getWaveManager().spawnDreadnought();   // P = boss Dreadnought (Stage 2)
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.Y)) {
            stage.getWaveManager().spawnAethelgard();    // Y = boss Aethelgard (Stage 3)
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) {
            stage.getWaveManager().spawnSkyFortress();    // 6 = boss SkyFortress (Stage 4)
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7)) {
            stage.getWaveManager().spawnLostVanguard();    // 7 = boss LostVanguard (Stage 5)
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            stage.getWaveManager().spawnSkyFortress();    // N = Skyfort
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.Y)) {
            stage.getWaveManager().spawnLostVanguard();    // Y = Him.
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            stage.spawnItem(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() - 40f, ItemType.SHOTPATT);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            stage.spawnItem(200f, 430f, ItemType.BULLET_VULCAN);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
            stage.spawnItemBox(320f, 430f, true);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
            stage.spawnItem(400f, 430f, ItemType.POWERUP);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) {
            stage.spawnItem(260f, 430f, ItemType.FAIRY);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) {
            stage.spawnItem(300f, 430f, ItemType.BOOST);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.J)) {
            int next = (stage.getPlayer().getAbilityLevel(Player.PowerUpAbility.SLOW_MOTION) % 3) + 1;
            stage.getPlayer().setAbilityLevel(Player.PowerUpAbility.SLOW_MOTION, next);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.K)) {
            int next = (stage.getPlayer().getAbilityLevel(Player.PowerUpAbility.SHIELD) % 3) + 1;
            stage.getPlayer().setAbilityLevel(Player.PowerUpAbility.SHIELD, next);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.L)) {
            int next = (stage.getPlayer().getAbilityLevel(Player.PowerUpAbility.WINGMAN_SUPPORT) % 3) + 1;
            stage.getPlayer().setAbilityLevel(Player.PowerUpAbility.WINGMAN_SUPPORT, next);
        }
    }

    // ====================================================
    // PAUSED
    // ====================================================

    private void updatePaused() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            resumePlaying();
            return;
        }

        switch (pauseMenu.render()) {
            case RESUME -> resumePlaying();
            case SAVE -> {
                boolean ok = SaveManager.getInstance().saveGame(stage.createSaveData());
                returnToMenu(true);
                menu.showMessage(ok ? "Game tersimpan." : "Gagal menyimpan game.");
            }
            case SETTINGS -> openSettings(Phase.PAUSED);
            case EXIT -> returnToMenu(true);
            case NONE -> { }
        }
    }

    // ====================================================
    // ENDED (game over / stage clear)
    // ====================================================

    private void endGame() {
        endedByClear = stage.isStageClear() && !stage.isGameOver();
        finalScore = stage.getScore();

        if (!scoreSubmitted) {
            scoreSubmitted = true;
            if (finalScore > 0) {
                scoreApi.submitScore(menu.getPlayerName(), (int) Math.min(finalScore, Integer.MAX_VALUE));
            }
        }

        endTimer = 0f;
        phase = Phase.ENDED;
        AudioManager.getInstance().stopBackgroundMusic();
    }

    private void updateEnded(float delta) {
        stage.update(delta);
        stage.render(batch, shapeRenderer);

        endOverlay.render(
            endedByClear ? "STAGE CLEAR" : "GAME OVER",
            endedByClear ? Color.GOLD : Color.SCARLET,
            finalScore,
            describeScoreStatus()
        );

        endTimer += delta;
        boolean skip = endTimer >= END_SKIP_DELAY
            && (Gdx.input.justTouched() || Gdx.input.isKeyJustPressed(Input.Keys.ENTER));
        if (skip || endTimer >= END_AUTO_DELAY) {
            returnToMenu(finalScore <= 0);
        }
    }

    private String describeScoreStatus() {
        if (finalScore <= 0) return "Skor 0 tidak dikirim ke leaderboard";
        String status = scoreApi.getStatus();
        if (status.startsWith("Gagal") || status.startsWith("Server")) return status;
        return "Skor dikirim sebagai " + menu.getPlayerName();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        menu.dispose();
        pauseMenu.dispose();
        settingsMenu.dispose();
        endOverlay.dispose();
        shopMenu.dispose();

        if (gameplayHud != null) gameplayHud.dispose();

        ObjectFactory.dispose();
        AssetManager.getInstance().dispose();
        AudioManager.getInstance().dispose();
    }
}
