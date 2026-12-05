package com.Vanguard.frontend;

import com.Vanguard.frontend.UI.EndOverlay;
import com.Vanguard.frontend.UI.MainMenu;
import com.Vanguard.frontend.UI.PauseMenu;
import com.Vanguard.frontend.UI.SettingsMenu;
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
 * Alur layar: MENU -> PLAYING <-> PAUSED, lalu ENDED (game over / stage clear) -> MENU.
 * SETTINGS bisa dibuka dari MENU maupun PAUSED, lalu kembali ke layar asalnya.
 * Menu, pause, save/load, dan leaderboard online berasal dari branch dayson; permainan itu sendiri
 * dijalankan oleh {@link StageFacade}.
 */
public class Main extends ApplicationAdapter {

    private enum Phase { MENU, PLAYING, PAUSED, ENDED, SETTINGS }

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
    private EndOverlay endOverlay;
    private ScoreApi scoreApi;

    private Phase phase = Phase.MENU;
    // Layar tempat halaman settings dibuka (MENU atau PAUSED)
    private Phase settingsReturn = Phase.MENU;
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
        // Dibuat setelah AudioManager.init() supaya volume tersimpan langsung diterapkan
        settingsMenu = new SettingsMenu();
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
            case ENDED -> updateEnded(delta);
            case SETTINGS -> updateSettings();
        }
    }

    // ====================================================
    // MENU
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

    private void startNewGame() {
        stage = new StageFacade();

        // Spawn contoh awal di layar
        stage.spawnItem(220f, 410f, ItemType.BULLET_VULCAN);
        stage.spawnItemBox(340f, 420f, true);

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
    // SETTINGS
    // ====================================================

    private void openSettings(Phase from) {
        settingsReturn = from;
        settingsMenu.open();
        phase = Phase.SETTINGS;
    }

    private void updateSettings() {
        if (settingsMenu.render() == SettingsMenu.Action.BACK) {
            phase = settingsReturn;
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

        handleDebugKeys();

        stage.update(delta);
        stage.render(batch, shapeRenderer);

        if (stage.isGameOver() || stage.isStageClear()) {
            endGame();
        }
    }

    /** Tombol uji dari branch merged (juga dibiarkan aktif atas keputusan tim). */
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
        // V = ganti special (Bomb <-> Missile)
        if (Gdx.input.isKeyJustPressed(Input.Keys.V)) {
            stage.getPlayer().switchSpecial();
        }
        // F = Fighter, B = Bouncer, N = Bunker, H = Homer, O = boss Dreadnought, I = item senjata
        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            stage.getWaveManager().spawnFighterAtRandomTop();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            stage.getWaveManager().spawnBouncerAtTopCorner();
        }
        // U = Interceptor, G = Gunship, T = Tank, M = Cruiser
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
//        if (Gdx.input.isKeyJustPressed(Input.Keys.O)) {
//            stage.getWaveManager().spawnOverlord();
//        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.O)) {
            stage.getWaveManager().spawnDreadnought();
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
        // Dunia tetap berjalan & digambar di belakang layar akhir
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
            // Leaderboard sudah di-refresh oleh ScoreApi setelah skor terkirim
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
        ObjectFactory.dispose();
        AssetManager.getInstance().dispose();
        AudioManager.getInstance().dispose();
    }
}
