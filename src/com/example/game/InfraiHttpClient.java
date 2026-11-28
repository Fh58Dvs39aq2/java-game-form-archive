package com.example.game;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class InfraiHttpClient {
    private static final String FORM_FILL_MARKER = "POST /v1/pdf/form/fill";
    private final HttpClient http;
    private final String baseUrl;
    private final String key;

    public InfraiHttpClient(String baseUrl, String key) {
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.baseUrl = baseUrl;
        this.key = key;
    }

    public byte[] fillForm(byte[] pdf, String fieldsJson) throws IOException, InterruptedException {
        String body = "{\"pdf\":\"" + encoded(pdf) + "\",\"fields\":" + fieldsJson + ",\"flatten\":true}";
        String envelope = post(FORM_FILL_MARKER.substring(5), body);
        Matcher match = Pattern.compile("\"url\"\\s*:\\s*\"([^\"]+)\"").matcher(envelope);
        if (!match.find()) throw new IOException("Infrai form response did not contain a PDF URL");
        String url = match.group(1);
        if (url.startsWith("data:application/pdf;base64,")) {
            return Base64.getDecoder().decode(url.substring("data:application/pdf;base64,".length()));
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(30)).header("Authorization", "Bearer " + key).GET().build();
        HttpResponse<byte[]> response = http.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() / 100 != 2) throw new IOException("Infrai PDF download failed: " + response.statusCode());
        return response.body();
    }

    public String archive(String bucket, String objectKey, byte[] pdf) throws IOException, InterruptedException {
        String body = "{\"data_base64\":\"" + encoded(pdf) + "\",\"content_type\":\"application/pdf\",\"idempotency_key\":\"" + objectKey + "\"}";
        return put("/v1/storage/object/put/" + bucket + "/" + objectKey, body);
    }

    private String encoded(byte[] value) { return Base64.getEncoder().encodeToString(value); }

    private String post(String path, String body) throws IOException, InterruptedException {
        return send("POST", path, body);
    }

    private String put(String path, String body) throws IOException, InterruptedException {
        return send("PUT", path, body);
    }

    private String send(String method, String path, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
            .timeout(Duration.ofSeconds(30)).header("Authorization", "Bearer " + key)
            .header("Content-Type", "application/json").method(method, HttpRequest.BodyPublishers.ofString(body)).build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        String envelope = response.body();
        if (!envelope.contains("\"ok\":true")) {
            throw new IOException("Infrai request rejected: " + envelope);
        }
        return envelope;
    }
}
