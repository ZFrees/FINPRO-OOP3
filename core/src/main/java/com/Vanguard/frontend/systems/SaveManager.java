package com.Vanguard.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

/** Menyimpan / memuat {@link GameSaveData} lewat libGDX Preferences (satu slot save). */
public class SaveManager {

    private static final String SAVE_FILE = "GalacticVanguardSave";
    private static final String KEY_DATA = "save_data";
    private static final String KEY_HAS_SAVE = "has_save";

    private static SaveManager instance;

    private final Preferences preferences;
    private final Json json;

    private SaveManager() {
        preferences = Gdx.app.getPreferences(SAVE_FILE);
        json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        json.setIgnoreUnknownFields(true);
    }

    public static SaveManager getInstance() {
        if (instance == null) {
            instance = new SaveManager();
        }
        return instance;
    }

    public boolean saveGame(GameSaveData data) {
        if (data == null) {
            Gdx.app.error("SaveManager", "Data save kosong.");
            return false;
        }
        try {
            preferences.putString(KEY_DATA, json.toJson(data));
            preferences.putBoolean(KEY_HAS_SAVE, true);
            preferences.flush();
            Gdx.app.log("SaveManager", "Game berhasil disimpan.");
            return true;
        } catch (Exception e) {
            Gdx.app.error("SaveManager", "Gagal menyimpan game.", e);
            return false;
        }
    }

    /** @return data save, atau null bila belum ada / rusak / versi tidak cocok. */
    public GameSaveData loadGame() {
        if (!hasSave()) return null;
        try {
            String jsonData = preferences.getString(KEY_DATA, "");
            if (jsonData == null || jsonData.isEmpty()) return null;

            GameSaveData data = json.fromJson(GameSaveData.class, jsonData);
            if (data == null || data.saveVersion != GameSaveData.CURRENT_VERSION) {
                Gdx.app.error("SaveManager", "Versi save tidak cocok, save diabaikan.");
                return null;
            }
            return data;
        } catch (Exception e) {
            Gdx.app.error("SaveManager", "Gagal memuat game.", e);
            return null;
        }
    }

    public boolean hasSave() {
        return preferences.getBoolean(KEY_HAS_SAVE, false);
    }

    public void deleteSave() {
        preferences.clear();
        preferences.flush();
    }
}
