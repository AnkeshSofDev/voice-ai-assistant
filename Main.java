package com.example.voiceassistant;

import java.io.File;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Voice AI Assistant
 * ------------------
 * 1. Records your voice (or accepts an existing .wav file)
 * 2. Transcribes it to text using OpenAI Whisper
 * 3. Sends the text to OpenAI Chat Completions to get an answer
 * 4. Prints the answer to the console
 *
 * Setup:
 *   Set your OpenAI API key as an environment variable before running:
 *     export OPENAI_API_KEY=sk-xxxxxxxx      (Mac/Linux)
 *     setx OPENAI_API_KEY "sk-xxxxxxxx"      (Windows)
 */
public class Main {

    public static void main(String[] args) {
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println("ERROR: Please set the OPENAI_API_KEY environment variable.");
            return;
        }

        OpenAIService openAIService = new OpenAIService(apiKey);
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Voice AI Assistant ===");
        System.out.println("1. Record from microphone");
        System.out.println("2. Use an existing .wav file");
        System.out.print("Choose an option (1 or 2): ");
        String choice = scanner.nextLine().trim();

        try {
            File audioFile;

            if (choice.equals("1")) {
                audioFile = new File("recording.wav");
                AudioRecorder recorder = new AudioRecorder();

                System.out.println("Recording... Press ENTER to stop.");
                recorder.startRecording(audioFile);
                scanner.nextLine();
                recorder.stopRecording();
                System.out.println("Recording saved to " + audioFile.getAbsolutePath());

            } else {
                System.out.print("Enter path to your .wav file: ");
                String path = scanner.nextLine().trim();
                audioFile = new File(path);
                if (!audioFile.exists()) {
                    System.err.println("File not found: " + path);
                    return;
                }
            }

            System.out.println("\nTranscribing audio...");
            String transcribedText = openAIService.transcribeAudio(Path.of(audioFile.getAbsolutePath()));
            System.out.println("You said: " + transcribedText);

            System.out.println("\nAsking OpenAI for an answer...");
            String answer = openAIService.getChatAnswer(transcribedText);
            System.out.println("\nAssistant: " + answer);

        } catch (Exception e) {
            System.err.println("Something went wrong: " + e.getMessage());
        }
    }
}
