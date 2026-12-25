package com.example.creatorreport;

import java.io.IOException;
import java.util.List;

public final class ReportService {
    private final PdfReportProcessor processor;
    private final InfraiEmailClient email;

    public ReportService(PdfReportProcessor processor, InfraiEmailClient email) {
        this.processor = processor;
        this.email = email;
    }

    public String deliver(List<String> processedItems, String recipient) throws IOException, InterruptedException {
        PdfReportProcessor.Report report = processor.process(processedItems);
        if (!report.hasContent()) return "SKIPPED";
        String id = email.send(recipient, "Your creator report", report.html());
        return "READY_TO_SEND:" + id + ":pdf-bytes=" + report.pdf().length;
    }
}
