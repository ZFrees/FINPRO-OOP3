package com.Vanguard.frontend;

import com.Vanguard.frontend.UI.*;
import com.Vanguard.frontend.objects.specials.SpecialUpgrade;
import com.Vanguard.frontend.objects.Player;
import com.Vanguard.frontend.objects.items.ItemType;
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
    private ShopMenu shopMenu;
    private EndOverlay endOverlay;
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
        shopMenu = new ShopMenu();
        endOverlay = new EndOverlay();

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

        handleControlKeys();

        stage.update(delta);
        stage.render(batch, shapeRenderer);

        gameplayHud.update(delta, stage.getPlayer());
        gameplayHud.render(stage.getPlayer());

        // Sesi belanja: muncul setelah layar hitam; pilihan player memulai stage berikutnya
        if (stage.isShopOpen()) {
            if (!stage.getPlayer().hasUpgradableSpecial()) {
                stage.completeShop(null);   // semua special sudah level 3: langsung lanjut
            } else {
                SpecialUpgrade choice = shopMenu.render(stage.getPlayer());
                if (choice != null) stage.completeShop(choice);
            }
        }

        if (stage.isGameOver() || stage.isStageClear()) {
            endGame();
        }
    }

    /** Tombol uji dari branch merged. */
    /** Tombol di luar Player.input(): ganti tembakan (C) dan ganti special (V). */
    private void handleControlKeys() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            stage.getPlayer().switchWeapon();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) {
            stage.getPlayer().switchSpecial();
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

        if (gameplayHud != null) gameplayHud.dispose();
        if (shopMenu != null) shopMenu.dispose();

        ObjectFactory.dispose();
        AssetManager.getInstance().dispose();
        AudioManager.getInstance().dispose();
    }
}
