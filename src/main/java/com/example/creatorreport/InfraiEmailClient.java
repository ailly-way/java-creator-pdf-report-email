package com.example.creatorreport;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

public final class InfraiEmailClient {
    private final HttpClient http;
    private final String key;

    public InfraiEmailClient(String key) {
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.key = key;
    }

    public String send(String to, String subject, String html) throws IOException, InterruptedException {
        // The application-facing call shape is infrai.email.send(...).
        String payload = "{\"to\":\"" + json(to) + "\",\"subject\":\"" + json(subject)
                + "\",\"html\":\"" + json(html) + "\"}";
        String requestId = UUID.randomUUID().toString();
        for (int attempt = 0; attempt < 3; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.infrai.cc/v1/email/send"))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + key)
                    .header("Content-Type", "application/json")
                    .header("Idempotency-Key", requestId)
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String envelope = response.body();
            if (envelope.contains("\"ok\":false") || envelope.contains("\"ok\": false")) {
                throw new IOException("Infrai email rejected: " + envelope);
            }
            if (response.statusCode() == 429 && attempt < 2) {
                long delay = response.headers().firstValue("Retry-After").map(Long::parseLong)
                        .orElse(1L << attempt);
                Thread.sleep(delay * 1000L);
                continue;
            }
            if (response.statusCode() >= 500) throw new IOException("Email service transport failure: " + response.statusCode());
            if (response.statusCode() >= 400) throw new IOException("Email request rejected: " + response.statusCode());
            return messageId(envelope);
        }
        throw new IOException("Email request was rate limited");
    }

    private String messageId(String envelope) {
        String marker = "\"message_id\":\"";
        int start = envelope.indexOf(marker);
        if (start < 0) return "accepted";
        int end = envelope.indexOf('"', start + marker.length());
        return envelope.substring(start + marker.length(), end);
    }

    private String json(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
