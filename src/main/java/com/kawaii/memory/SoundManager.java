package com.kawaii.memory;

import javax.sound.sampled.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundManager {
    private static double volume = 0.5;
    private static boolean muted = false;
    private static final ExecutorService audioExecutor = Executors.newCachedThreadPool();
    private static MediaPlayer mediaPlayer;

    public static void setVolume(double vol) {
        volume = Math.max(0, Math.min(1, vol));
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(volume);
        }
    }

    public static double getVolume() {
        return volume;
    }

    public static void startBackgroundMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
            return;
        }

        try {
            URL resource = SoundManager.class.getResource("/com/kawaii/memory/assets/background_music.mp3");
            if (resource == null) {
                System.err.println("Could not find background music file!");
                return;
            }

            Media media = new Media(resource.toString());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            mediaPlayer.setVolume(volume);
            mediaPlayer.setMute(muted);
            mediaPlayer.play();
        } catch (Exception e) {
            System.err.println("Error starting background music: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void stopBackgroundMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }

    public static void playFlip() {
        audioExecutor.submit(() -> playToneSync(440, 60, 0.3));
    }

    public static void playMatch() {
        audioExecutor.submit(() -> {
            playToneSync(523, 150, 0.4);
            sleep(100);
            playToneSync(659, 150, 0.4);
            sleep(100);
            playToneSync(784, 300, 0.3);
        });
    }

    public static void playError() {
        audioExecutor.submit(() -> playToneSync(220, 200, 0.15));
    }

    public static void playWin() {
        audioExecutor.submit(() -> {
            int[] notes = { 523, 659, 784, 1046 };
            for (int note : notes) {
                playToneSync(note, 200, 0.4);
                sleep(150);
            }
        });
    }

    public static void playPowerUp() {
        audioExecutor.submit(() -> {
            for (int i = 400; i < 600; i += 40) {
                playToneSync(i, 40, 0.4);
                sleep(30);
            }
        });
    }

    private static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (Exception e) {
        }
    }

    private static void playToneSync(int frequency, int durationMs, double relativeVol) {
        if (muted || volume <= 0.05)
            return;

        try {
            float sampleRate = 44100;
            int numSamples = (int) (durationMs * sampleRate / 1000);
            byte[] buffer = new byte[numSamples];

            double vol = volume * relativeVol;

            for (int i = 0; i < numSamples; i++) {
                double angle = 2.0 * Math.PI * i / (sampleRate / frequency);
                double wave = Math.sin(angle) * vol * 127.0;

                // Extra soft Attack/Release envelope (25% fade in, 25% fade out)
                int envelopeSamples = numSamples / 4;
                if (i < envelopeSamples) {
                    wave *= (i / (double) envelopeSamples);
                } else if (i > numSamples - envelopeSamples) {
                    wave *= ((numSamples - i) / (double) envelopeSamples);
                }

                buffer[i] = (byte) wave;
            }

            AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, true);
            SourceDataLine line = AudioSystem.getSourceDataLine(format);
            line.open(format);
            line.start();
            line.write(buffer, 0, buffer.length);
            line.drain();
            line.close();
        } catch (Exception e) {
        }
    }
}
