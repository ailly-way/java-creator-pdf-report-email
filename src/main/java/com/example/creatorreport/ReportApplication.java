package com.example.creatorreport;

import java.util.List;

public final class ReportApplication {
    public static void main(String[] args) throws Exception {
        ReportConfig config = ReportConfig.fromEnvironment();
        ReportService service = new ReportService(new PdfReportProcessor(), new InfraiEmailClient(config.apiKey()));
        System.out.println(service.deliver(List.of("weekly orders processed", "refund review complete"), config.recipient()));
    }
}
