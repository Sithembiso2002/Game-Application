package com.sesothogame.utils;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * SoundManager - Handles all audio functionality for the Sesotho Learning Game
 * Supports sound effects, background music, and voice narration
 */
public class SoundManager {

    // Sound types
    public enum SoundType {
        BACKGROUND_MUSIC,
        CORRECT_ANSWER,
        WRONG_ANSWER,
        BUTTON_CLICK,
        GAME_START,
        GAME_OVER,
        LEVEL_COMPLETE,
        TIMER_TICK,
        TIME_WARNING,
        QUESTION_READ,
        VOICE_NARRATION
    }

    // Music tracks
    public enum MusicTrack {
        MAIN_MENU("s1.mp3");
        //GAME_PLAY("game_play.mp3"),
        //RESULTS("results.mp3"),
       // VICTORY("victory.mp3");

        private final String fileName;

        MusicTrack(String fileName) {
            this.fileName = fileName;
        }

        public String getFileName() {
            return fileName;
        }
    }

    // Singleton instance
    private static SoundManager instance;

    // Audio resources
    private final Map<SoundType, AudioClip> soundEffects;
    private MediaPlayer backgroundMusic;
    private MediaPlayer voicePlayer;

    // Settings
    private double soundEffectsVolume = 1.0;
    private double musicVolume = 0.5;
    private double voiceVolume = 1.0;
    private boolean soundEnabled = true;
    private boolean musicEnabled = true;
    private boolean voiceEnabled = true;

    // File paths
    private static final String SOUNDS_DIR = "/sounds/";
    private static final String MUSIC_DIR = "/sounds/";
    private static final String VOICE_DIR = "/sounds/";

    private SoundManager() {
        soundEffects = new HashMap<>();
        loadDefaultSounds();
    }

    /**
     * Get the singleton instance
     */
    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /**
     * Load default sound effects
     */
    private void loadDefaultSounds() {
        try {
            // Load essential sound effects
            loadSound(SoundType.BUTTON_CLICK, "button_click.wav");
            loadSound(SoundType.CORRECT_ANSWER, "correct_answer.wav");
            loadSound(SoundType.WRONG_ANSWER, "wrong_answer.wav");
            loadSound(SoundType.GAME_START, "game_start.wav");
            loadSound(SoundType.GAME_OVER, "game_over.wav");
            loadSound(SoundType.LEVEL_COMPLETE, "level_complete.wav");
            loadSound(SoundType.TIMER_TICK, "timer_tick.wav");
            loadSound(SoundType.TIME_WARNING, "time_warning.wav");

        } catch (Exception e) {
            System.err.println("Error loading default sounds: " + e.getMessage());
        }
    }

    /**
     * Load a sound effect from file
     */
    public void loadSound(SoundType type, String fileName) {
        try {
            URL soundUrl = getClass().getResource(SOUNDS_DIR + fileName);
            if (soundUrl != null) {
                AudioClip clip = new AudioClip(soundUrl.toString());
                clip.setVolume(soundEffectsVolume);
                soundEffects.put(type, clip);
            } else {
                System.err.println("Sound file not found: " + fileName);
            }
        } catch (Exception e) {
            System.err.println("Error loading sound " + fileName + ": " + e.getMessage());
        }
    }

    /**
     * Play a sound effect
     */
    public void playSound(SoundType type) {
        if (!soundEnabled) return;

        AudioClip clip = soundEffects.get(type);
        if (clip != null) {
            clip.setVolume(soundEffectsVolume);
            clip.play();
        }
    }

    /**
     * Play a sound effect once (stop if already playing)
     */
    public void playSoundOnce(SoundType type) {
        if (!soundEnabled) return;

        AudioClip clip = soundEffects.get(type);
        if (clip != null) {
            if (clip.isPlaying()) {
                clip.stop();
            }
            clip.setVolume(soundEffectsVolume);
            clip.play();
        }
    }

    /**
     * Play background music
     */
    public void playMusic(MusicTrack track) {
        if (!musicEnabled) return;

        stopMusic();

        try {
            URL musicUrl = getClass().getResource(MUSIC_DIR + track.getFileName());
            if (musicUrl != null) {
                Media media = new Media(musicUrl.toString());
                backgroundMusic = new MediaPlayer(media);
                backgroundMusic.setVolume(musicVolume);
                backgroundMusic.setCycleCount(MediaPlayer.INDEFINITE);
                backgroundMusic.play();
            }
        } catch (Exception e) {
            System.err.println("Error playing music " + track + ": " + e.getMessage());
        }
    }

    /**
     * Play voice narration
     */
    public void playVoice(String fileName) {
        if (!voiceEnabled) return;

        stopVoice();

        try {
            URL voiceUrl = getClass().getResource(VOICE_DIR + fileName);
            if (voiceUrl != null) {
                Media media = new Media(voiceUrl.toString());
                voicePlayer = new MediaPlayer(media);
                voicePlayer.setVolume(voiceVolume);
                voicePlayer.play();
            }
        } catch (Exception e) {
            System.err.println("Error playing voice " + fileName + ": " + e.getMessage());
        }
    }

    /**
     * Stop background music
     */
    public void stopMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.dispose();
            backgroundMusic = null;
        }
    }

    /**
     * Stop voice narration
     */
    public void stopVoice() {
        if (voicePlayer != null) {
            voicePlayer.stop();
            voicePlayer.dispose();
            voicePlayer = null;
        }
    }

    /**
     * Pause background music
     */
    public void pauseMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.pause();
        }
    }

    /**
     * Resume background music
     */
    public void resumeMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.play();
        }
    }

    /**
     * Set sound effects volume (0.0 to 1.0)
     */
    public void setSoundEffectsVolume(double volume) {
        this.soundEffectsVolume = Math.max(0.0, Math.min(1.0, volume));

        // Update all loaded sound effects
        for (AudioClip clip : soundEffects.values()) {
            clip.setVolume(soundEffectsVolume);
        }
    }

    /**
     * Set music volume (0.0 to 1.0)
     */
    public void setMusicVolume(double volume) {
        this.musicVolume = Math.max(0.0, Math.min(1.0, volume));
        if (backgroundMusic != null) {
            backgroundMusic.setVolume(musicVolume);
        }
    }

    /**
     * Set voice volume (0.0 to 1.0)
     */
    public void setVoiceVolume(double volume) {
        this.voiceVolume = Math.max(0.0, Math.min(1.0, volume));
        if (voicePlayer != null) {
            voicePlayer.setVolume(voiceVolume);
        }
    }

    /**
     * Enable/disable all sound
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        if (!enabled) {
            stopAllSounds();
        }
    }

    /**
     * Enable/disable music
     */
    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        if (!enabled) {
            stopMusic();
        } else if (backgroundMusic == null) {
            // Auto-play main menu music if enabled
            playMusic(MusicTrack.MAIN_MENU);
        }
    }

    /**
     * Enable/disable voice
     */
    public void setVoiceEnabled(boolean enabled) {
        this.voiceEnabled = enabled;
        if (!enabled) {
            stopVoice();
        }
    }

    /**
     * Stop all sounds
     */
    public void stopAllSounds() {
        for (AudioClip clip : soundEffects.values()) {
            if (clip.isPlaying()) {
                clip.stop();
            }
        }
        stopMusic();
        stopVoice();
    }

    /**
     * Preload all sound effects to reduce lag
     */
    public void preloadSounds() {
        // Play each sound once at zero volume to preload
        double savedVolume = soundEffectsVolume;
        setSoundEffectsVolume(0.0);

        for (SoundType type : soundEffects.keySet()) {
            playSoundOnce(type);
        }

        setSoundEffectsVolume(savedVolume);
    }

    /**
     * Play question-specific voice (e.g., Sesotho pronunciation)
     */
    public void playQuestionVoice(String questionText) {
        if (!voiceEnabled) return;

        // Generate a filename from the question text
        String voiceFile = generateVoiceFilename(questionText);
        playVoice(voiceFile);
    }

    /**
     * Generate voice filename from text
     */
    private String generateVoiceFilename(String text) {
        // Simple implementation - in real app, you'd have pre-recorded audio files
        // This could use a mapping or generate filename from hash
        String normalized = text.toLowerCase()
                .replaceAll("[^a-z]", "_")
                .replaceAll("_{2,}", "_")
                .replaceAll("^_|_$", "");

        return normalized.substring(0, Math.min(normalized.length(), 50)) + ".mp3";
    }

    /**
     * Play positive feedback sound with variations
     */
    public void playPositiveFeedback() {
        if (!soundEnabled) return;

        // Randomly choose from different positive sounds
        SoundType[] positiveSounds = {
                SoundType.CORRECT_ANSWER,
                SoundType.LEVEL_COMPLETE
        };

        int randomIndex = (int) (Math.random() * positiveSounds.length);
        playSound(positiveSounds[randomIndex]);
    }

    /**
     * Play negative feedback sound
     */
    public void playNegativeFeedback() {
        playSound(SoundType.WRONG_ANSWER);
    }

    /**
     * Play timer countdown sounds
     */
    public void playTimerSound(int secondsLeft) {
        if (!soundEnabled) return;

        if (secondsLeft <= 5 && secondsLeft > 0) {
            playSoundOnce(SoundType.TIME_WARNING);
        } else if (secondsLeft % 5 == 0) {
            playSoundOnce(SoundType.TIMER_TICK);
        }
    }

    /**
     * Save audio settings
     */
    public void saveSettings() {
        // Save to preferences or file
        // For example, using Java Preferences API
        /*
        Preferences prefs = Preferences.userNodeForPackage(SoundManager.class);
        prefs.putBoolean("soundEnabled", soundEnabled);
        prefs.putBoolean("musicEnabled", musicEnabled);
        prefs.putBoolean("voiceEnabled", voiceEnabled);
        prefs.putDouble("soundVolume", soundEffectsVolume);
        prefs.putDouble("musicVolume", musicVolume);
        prefs.putDouble("voiceVolume", voiceVolume);
        */
    }

    /**
     * Load audio settings
     */
    public void loadSettings() {
        // Load from preferences or file
        /*
        Preferences prefs = Preferences.userNodeForPackage(SoundManager.class);
        soundEnabled = prefs.getBoolean("soundEnabled", true);
        musicEnabled = prefs.getBoolean("musicEnabled", true);
        voiceEnabled = prefs.getBoolean("voiceEnabled", true);
        soundEffectsVolume = prefs.getDouble("soundVolume", 1.0);
        musicVolume = prefs.getDouble("musicVolume", 0.5);
        voiceVolume = prefs.getDouble("voiceVolume", 1.0);
        */
    }

    /**
     * Check if sound is enabled
     */
    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    /**
     * Check if music is enabled
     */
    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    /**
     * Check if voice is enabled
     */
    public boolean isVoiceEnabled() {
        return voiceEnabled;
    }

    /**
     * Get current sound effects volume
     */
    public double getSoundEffectsVolume() {
        return soundEffectsVolume;
    }

    /**
     * Get current music volume
     */
    public double getMusicVolume() {
        return musicVolume;
    }

    /**
     * Get current voice volume
     */
    public double getVoiceVolume() {
        return voiceVolume;
    }

    /**
     * Clean up resources
     */
    public void dispose() {
        stopAllSounds();
        soundEffects.clear();
    }

    /**
     * Utility method to create default sound directory structure
     */
    public static void createSoundDirectories() {
        // This would create the necessary directories for sound files
        // In a real application, you might want to ensure directories exist
        System.out.println("Sound directories should be at:");
        System.out.println("  Sounds: src/main/resources/sounds/");
        System.out.println("  Music: src/main/resources/music/");
        System.out.println("  Voice: src/main/resources/voice/");
    }
}