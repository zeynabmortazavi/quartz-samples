package org.example;

import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;

import java.time.Instant;

/**
 * SimplePrintJob
 * Minimal Quartz job to demonstrate core concepts (Job, JobDetail, Trigger).
 * No concurrency or persistence annotations are used.
 * Reads a "message" from JobDataMap and prints it with timestamp.
 */
public class SimplePrintJob implements Job {
    @Override
    public void execute(JobExecutionContext context) {
        System.out.println("SimplePrintJob Starts");
        JobDataMap dataMap = context.getJobDetail().getJobDataMap();
        String message = dataMap.getString("message");
        System.out.printf("[SimplePrintJob] message='%s' at=%s thread=%s%n",
                message, Instant.now(), Thread.currentThread().getName());
        System.out.println("SimplePrintJob Ends");
    }
}