package org.example;

import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;

/**
 * OverlappingJob
 * Demonstrates a job that is safe to overlap when each run
 * is independent and idempotent. Useful when maximizing throughput
 * via parallel execution (e.g., batching notifications to distinct recipients).
 */

public class OverlappingJob implements Job {
    @Override
    public void execute(JobExecutionContext ctx) {
        String fireId = ctx.getFireInstanceId();
        JobDataMap map = ctx.getJobDetail().getJobDataMap();
        String thread = Thread.currentThread().getName();
        long start = System.currentTimeMillis();
        System.out.printf("[START] fireId=%s thread=%s at %d%n", fireId, thread, start);
        try {
            // Simulate work that exceeds the trigger interval:
            // Quartz launches new instances while the previous one is still running.
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long end = System.currentTimeMillis();
        System.out.printf("[END  ] fireId=%s thread=%s at %d (took ~%dms)%n",
                 fireId, thread, end, (end - start));
    }
}
