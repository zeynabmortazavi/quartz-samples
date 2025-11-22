package org.example;

import org.springframework.stereotype.Service;

@Service
public class ReportService {
    public void generateDailyReport() {
        // write CSV, push to S3, update DB, etc.
        System.out.println("Generating daily report...");
    }
}
