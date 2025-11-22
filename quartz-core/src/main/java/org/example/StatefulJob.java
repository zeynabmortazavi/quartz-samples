package org.example;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.PersistJobDataAfterExecution;

/**
 * StatefulJob
 * Demonstrates a stateful, non-idempotent job that must not overlap.
 * Uses JobDataMap to store a run counter across executions.

 * Use @PersistJobDataAfterExecution for jobs that need to maintain state
 * Use @DisallowConcurrentExecution to prevent parallel execution
 */
@DisallowConcurrentExecution
@PersistJobDataAfterExecution
public class StatefulJob implements Job {

    private static final String COUNT_KEY = "count";

    @Override
    public void execute(JobExecutionContext ctx) {
        // With RAMJobStore this state lives only while the process runs.
        // Use JDBCJobStore to persist across restarts.
        JobDataMap map = ctx.getJobDetail().getJobDataMap();
        int count = map.containsKey(COUNT_KEY) ? map.getInt(COUNT_KEY) : 0;
        count++;
        map.put(COUNT_KEY, count);

        String fireId = ctx.getFireInstanceId();
        String thread = Thread.currentThread().getName();
        long start = System.currentTimeMillis();

        System.out.printf("[START] #%d fireId=%s thread=%s at %d%n", count, fireId, thread, start);

        try {
            Thread.sleep(5000); // simulate long work
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long end = System.currentTimeMillis();
        System.out.printf("[END  ] #%d fireId=%s thread=%s at %d (took ~%dms)%n",
                count, fireId, thread, end, (end - start));
    }
}
