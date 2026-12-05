
package com.Vanguard.frontend.Manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

public class SaveManager {

    private static final String SAVE_FILE = "GalacticVanguardSave";

    private static SaveManager instance;

    private final Preferences preferences;
    private final Json json;

    private SaveManager() {
        preferences = Gdx.app.getPreferences(SAVE_FILE);

        json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
    }

    public static SaveManager getInstance() {
        if (instance == null) {
            instance = new SaveManager();
        }

        return instance;
    }

    public void saveGame(GameSaveData data) {
        if (data == null) {
            Gdx.app.error("SaveManager", "Data save kosong.");
            return;
        }

        try {
            String jsonData = json.toJson(data);

            preferences.putString("save_data", jsonData);
            preferences.putBoolean("has_save", true);
            preferences.flush();

            Gdx.app.log("SaveManager", "Game berhasil disimpan.");

        } catch (Exception e) {
            Gdx.app.error("SaveManager", "Gagal menyimpan game.", e);
        }
    }

    public GameSaveData loadGame() {
        if (!hasSave()) {
            return null;
        }

        try {
            String jsonData = preferences.getString("save_data");

            if (jsonData == null || jsonData.isEmpty()) {
                return null;
            }

            GameSaveData data = json.fromJson(GameSaveData.class, jsonData);

            Gdx.app.log("SaveManager", "Game berhasil dimuat.");

            return data;

        } catch (Exception e) {
            Gdx.app.error("SaveManager", "Gagal memuat game.", e);
            return null;
        }
    }

    public boolean hasSave() {
        return preferences.getBoolean("has_save", false);
    }

    public void deleteSave() {
        preferences.clear();
        preferences.flush();

        Gdx.app.log("SaveManager", "Save berhasil dihapus.");
    }
}
