package com.galacta_ru.core;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class SoundManager {
    private final Map<String, Clip> clips = new HashMap<>();
    private Clip bgmClip;
    private boolean muted = false;

    public void loadSound(String name, String resourcePath) {
        Clip clip = openClip(resourcePath);
        if (clip != null) {
            clips.put(name, clip);
        }
    }

    public void loadMusic(String resourcePath) {
        if (bgmClip != null) {
            bgmClip.stop();
            bgmClip.close();
            bgmClip = null;
        }
        bgmClip = openClip(resourcePath);
    }

    private Clip openClip(String resourcePath) {
        try {
            URL url = getClass().getResource(resourcePath);
            if (url != null) {
                try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(url)) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(audioIn);
                    return clip;
                }
            }

            String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
            try (InputStream rawIs = getClass().getClassLoader().getResourceAsStream(normalized)) {
                if (rawIs != null) {
                    try (BufferedInputStream bis = new BufferedInputStream(rawIs);
                         AudioInputStream audioIn = AudioSystem.getAudioInputStream(bis)) {
                        Clip clip = AudioSystem.getClip();
                        clip.open(audioIn);
                        return clip;
                    }
                }
            }

            Path[] candidates = new Path[] {
                Paths.get("resources").resolve(normalized),
                Paths.get("Galact_Rumbler", "resources").resolve(normalized)
            };
            for (Path candidate : candidates) {
                File file = candidate.toFile();
                if (file.exists() && file.isFile()) {
                    try (FileInputStream fis = new FileInputStream(file);
                         BufferedInputStream bis = new BufferedInputStream(fis);
                         AudioInputStream audioIn = AudioSystem.getAudioInputStream(bis)) {
                        Clip clip = AudioSystem.getClip();
                        clip.open(audioIn);
                        return clip;
                    }
                }
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("[Audio no cargado]: " + resourcePath + " -> " + e.getMessage());
        }
        return null;
    }

    public void play(String name) {
        if (muted) {
            return;
        }
        Clip clip = clips.get(name);
        if (clip != null) {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            clip.start();
        }
    }

    public void loopMusic() {
        if (muted || bgmClip == null) {
            return;
        }
        if (!bgmClip.isRunning()) {
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void restartMusic() {
        if (bgmClip == null) {
            return;
        }
        bgmClip.stop();
        bgmClip.setFramePosition(0);
        if (!muted) {
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void pauseMusic() {
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
        }
    }

    public void stopMusic() {
        if (bgmClip != null) {
            bgmClip.stop();
            bgmClip.setFramePosition(0);
        }
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (muted) {
            pauseMusic();
        } else if (bgmClip != null && bgmClip.getFramePosition() > 0) {
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public boolean isMuted() {
        return muted;
    }
}