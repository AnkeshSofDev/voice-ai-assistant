package com.example.voiceassistant;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Handles all communication with the OpenAI API:
 *  - Whisper API for speech-to-text (audio -> text)
 *  - Chat Completions API for generating an answer (text -> text)
 */
public class OpenAIService {

    private static final String TRANSCRIBE_URL = "https://api.openai.com/v1/audio/transcriptions";
    private static final String CHAT_URL = "https://api.openai.com/v1/chat/completions";

    private final String apiKey;
    private final HttpClient client;

    public OpenAIService(String apiKey) {
        this.apiKey = apiKey;
        this.client = HttpClient.newHttpClient();
    }

    /**
     * Sends an audio file to OpenAI's Whisper endpoint and returns the transcribed text.
     */
    public String transcribeAudio(Path audioFilePath) throws IOException, InterruptedException {
        String boundary = "----VoiceAssistantBoundary" + UUID.randomUUID();
        byte[] audioBytes = Files.readAllBytes(audioFilePath);
        String fileName = audioFilePath.getFileName().toString();

        var byteArrayBody = new java.io.ByteArrayOutputStream();
        byteArrayBody.write(("--" + boundary + "\r\n").getBytes());
        byteArrayBody.write(("Content-Disposition: form-data; name=\"model\"\r\n\r\n").getBytes());
        byteArrayBody.write(("whisper-1\r\n").getBytes());

        byteArrayBody.write(("--" + boundary + "\r\n").getBytes());
        byteArrayBody.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + fileName + "\"\r\n").getBytes());
        byteArrayBody.write(("Content-Type: audio/wav\r\n\r\n").getBytes());
        byteArrayBody.write(audioBytes);
        byteArrayBody.write(("\r\n--" + boundary + "--\r\n").getBytes());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TRANSCRIBE_URL))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(byteArrayBody.toByteArray()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Whisper API error (" + response.statusCode() + "): " + response.body());
        }

        JSONObject json = new JSONObject(response.body());
        return json.getString("text");
    }

    /**
     * Sends a text prompt to OpenAI's Chat Completions endpoint and returns the model's answer.
     */
    public String getChatAnswer(String userText) throws IOException, InterruptedException {
        JSONObject payload = new JSONObject();
        payload.put("model", "gpt-4o-mini"); // change model name here if needed
        JSONArray messages = new JSONArray();

        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", "You are a helpful voice assistant. Keep answers concise and clear.");
        messages.put(systemMessage);

        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", userText);
        messages.put(userMessage);

        payload.put("messages", messages);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(CHAT_URL))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Chat API error (" + response.statusCode() + "): " + response.body());
        }

        JSONObject json = new JSONObject(response.body());
        return json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content");
    }
}
