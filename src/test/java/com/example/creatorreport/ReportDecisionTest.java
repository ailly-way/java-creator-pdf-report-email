package com.example.creatorreport;

import java.util.List;

public final class ReportDecisionTest {
    public static void main(String[] args) throws Exception {
        PdfReportProcessor processor = new PdfReportProcessor();
        if (processor.process(List.of()).hasContent()) throw new AssertionError("empty report must not be eligible");
        if (!processor.process(List.of("order review")).hasContent()) throw new AssertionError("processed content must be eligible");
        System.out.println("ReportDecisionTest: PASS");
    }
}
