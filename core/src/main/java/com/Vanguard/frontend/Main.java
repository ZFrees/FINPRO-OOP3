package com.Vanguard.frontend;

import com.Vanguard.frontend.UI.GameScreen;
import com.Vanguard.frontend.systems.AssetManager;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Application entry point. Owns the shared SpriteBatch and switches between screens. */
public class Main extends Game {
    private SpriteBatch batch;

    @Override
    public void create() {
        batch = new SpriteBatch();
        AssetManager.getInstance().init();

        setScreen(new GameScreen(this, false));
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    @Override
    public void dispose() {
        super.dispose();                       // Game.dispose() only calls hide() on the screen
        if (getScreen() != null) getScreen().dispose();
        batch.dispose();
        AssetManager.getInstance().dispose();  // owns every texture loaded from assets/
    }
}
