package com.Vanguard.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

public class AudioManager implements Disposable {
    private static AudioManager instance;
    public static final String SFX_PLAYER_SHOOT = "player_shoot";
    public static final String SFX_PLAYER_SPECIAL = "player_special";
    public static final String SFX_PLAYER_DESTROY = "player_destroy";
    public static final String SFX_ENEMY_DESTROY = "enemy_destroy";
    public static final String SFX_ENEMY_SHOOT = "enemy_shoot";

    /** Jeda minimum antar pemutaran SFX yang sama (detik) agar tidak menumpuk/berisik. */
    private static final float MIN_REPLAY_GAP = 0.04f;

    private float sfxVolume = 0.30f;
    private final Map<String, Long> lastPlayedNanos = new HashMap<>();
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
        // SFX (file yang belum ada dilewati begitu saja)
        registerSound(SFX_PLAYER_SHOOT, "audio/sfx/player_shoot.wav");
        registerSound(SFX_PLAYER_SPECIAL, "audio/sfx/player_special.wav");
        registerSound(SFX_PLAYER_DESTROY, "audio/sfx/player_destroy.mp3");
        registerSound(SFX_ENEMY_DESTROY, "audio/sfx/enemy_destroy.wav");
        registerSound(SFX_ENEMY_SHOOT, "audio/sfx/enemy_shoot.mp3");
        registerSound("pick", "audio/sfx/TWINKLE.wav");

        // Musik selama permainan berjalan
        registerBackgroundMusic("audio/music/gameplay.mp3");
    }

    /** Mulai musik gameplay dari awal (game baru / load). */
    public void restartBackgroundMusic() {
        if (background_music == null) return;
        background_music.stop();
        background_music.play();
    }

    /** Jeda musik (menu pause); lanjut dengan {@link #playBackgroundMusic()}. */
    public void pauseBackgroundMusic() {
        if (background_music != null && background_music.isPlaying()) {
            background_music.pause();
        }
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
        if (sound == null) return;
        long now = System.nanoTime();
        Long last = lastPlayedNanos.get(key);
        if (last != null && (now - last) < (long) (MIN_REPLAY_GAP * 1_000_000_000L)) return;
        lastPlayedNanos.put(key, now);
        sound.play(sfxVolume);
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
