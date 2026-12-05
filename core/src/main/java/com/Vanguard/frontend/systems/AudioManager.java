package com.Vanguard.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

public class AudioManager implements Disposable {
    private static AudioManager instance;
    private float sfxVolume = 0.10f;
    private float musicVolume = 0.35f;

    // Cache Audio
    private final Map<String, Sound> soundMap;
    private Music background_music;

    private AudioManager() {
        soundMap = new HashMap<>();
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    // ========================================================================
    // Register & Play Audio
    // ========================================================================

    // Audio SFX
    public void registerSound(String key, String filename) {
        if (key == null || filename == null || filename.isBlank()) {
            return;
        }
        if (Gdx.files != null && Gdx.audio != null && Gdx.files.internal(filename).exists()) {
            Sound existing = soundMap.get(key);
            if (existing != null) {
                existing.dispose();
            }
            soundMap.put(key, Gdx.audio.newSound(Gdx.files.internal(filename)));
        }
    }

    // Audio Background Music
    public void registerBackgroundMusic(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        if (Gdx.files != null && Gdx.audio != null && Gdx.files.internal(filename).exists()) {
            if (background_music != null) {
                background_music.dispose();
            }
            background_music = Gdx.audio.newMusic(Gdx.files.internal(filename));
            background_music.setLooping(true);
            background_music.setVolume(musicVolume);
        }
    }

    public void init() {
        // SFX (siap memuat otomatis saat file audio ditambahkan ke assets/audio/sfx/)
        registerSound("death", "audio/sfx/DEAD.wav");
        registerSound("shoot", "audio/sfx/GUN.wav");
        registerSound("pick", "audio/sfx/TWINKLE.wav");

        // Music Background (siap memuat otomatis saat file BGM ditambahkan ke assets/audio/music/)
        registerBackgroundMusic("audio/music/BGM.mp3");
    }

    public void playBackgroundMusic() {
        if (background_music != null && !background_music.isPlaying()) {
            background_music.play();
        }
    }

    public void stopBackgroundMusic() {
        if (background_music != null && background_music.isPlaying()) {
            background_music.stop();
        }
    }

    public void playSound(String key) {
        Sound sound = soundMap.get(key);
        if (sound != null) {
            sound.play(sfxVolume);
        }
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(float sfxVolume) {
        this.sfxVolume = Math.max(0f, Math.min(1f, sfxVolume));
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public void setMusicVolume(float musicVolume) {
        this.musicVolume = Math.max(0f, Math.min(1f, musicVolume));
        if (background_music != null) {
            background_music.setVolume(this.musicVolume);
        }
    }

    @Override
    public void dispose() {
        if (background_music != null) {
            background_music.dispose();
            background_music = null;
        }
        for (Sound sound : soundMap.values()) {
            if (sound != null) {
                sound.dispose();
            }
        }
        soundMap.clear();
    }
}
