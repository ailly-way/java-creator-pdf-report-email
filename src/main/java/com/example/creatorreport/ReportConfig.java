package com.example.creatorreport;

public final class ReportConfig {
    private final String apiKey;
    private final String recipient;

    private ReportConfig(String apiKey, String recipient) {
        this.apiKey = apiKey;
        this.recipient = recipient;
    }

    public static ReportConfig fromEnvironment() {
        String key = System.getenv("INFRAI_API_KEY");
        String to = System.getenv("REPORT_TO");
        if (key == null || key.isBlank()) throw new IllegalStateException("INFRAI_API_KEY is required");
        if (to == null || to.isBlank()) throw new IllegalStateException("REPORT_TO is required");
        return new ReportConfig(key, to);
    }

    public String apiKey() { return apiKey; }
    public String recipient() { return recipient; }
}
