package com.example.creatorreport;

import java.nio.charset.StandardCharsets;
import java.util.List;

public final class PdfReportProcessor {
    public record Report(List<String> items, byte[] pdf, String html) {
        public boolean hasContent() { return !items.isEmpty(); }
    }

    public Report process(List<String> processedItems) {
        StringBuilder body = new StringBuilder("Creator report\n");
        StringBuilder html = new StringBuilder("<h1>Creator report</h1><ul>");
        for (String item : processedItems) {
            body.append("- ").append(item).append('\n');
            html.append("<li>").append(escape(item)).append("</li>");
        }
        html.append("</ul>");
        byte[] pdf = ("%PDF-1.4\n" + body + "%%EOF\n").getBytes(StandardCharsets.UTF_8);
        return new Report(List.copyOf(processedItems), pdf, html.toString());
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
