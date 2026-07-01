package com.example.voiceassistant;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * Records audio from the default microphone and saves it as a WAV file.
 */
public class AudioRecorder {

    private TargetDataLine targetLine;
    private AudioFormat format;

    public AudioRecorder() {
        // 16kHz, 16-bit, mono — good quality/size tradeoff for Whisper
        this.format = new AudioFormat(16000.0f, 16, 1, true, false);
    }

    public void startRecording(File outputFile) throws LineUnavailableException, IOException {
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);

        if (!AudioSystem.isLineSupported(info)) {
            throw new LineUnavailableException("Microphone line not supported on this system.");
        }

        targetLine = (TargetDataLine) AudioSystem.getLine(info);
        targetLine.open(format);
        targetLine.start();

        AudioInputStream audioInputStream = new AudioInputStream(targetLine);

        // Runs in a separate thread so we can stop recording on command
        Thread recordingThread = new Thread(() -> {
            try {
                AudioSystem.write(audioInputStream, AudioFileFormat.Type.WAVE, outputFile);
            } catch (IOException e) {
                System.err.println("Error writing audio file: " + e.getMessage());
            }
        });
        recordingThread.start();
    }

    public void stopRecording() {
        if (targetLine != null) {
            targetLine.stop();
            targetLine.close();
        }
    }
}
