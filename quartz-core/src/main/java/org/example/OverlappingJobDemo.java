package org.example;

import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.Trigger;

import static org.quartz.JobBuilder.newJob;
import static org.quartz.SimpleScheduleBuilder.simpleSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

/**
 * OverlappingJobDemo
 * Shows how jobs can overlap when concurrent execution is allowed
 * and the job takes longer than the trigger interval.
 */
public class OverlappingJobDemo {
    public static void main(String[] args) throws Exception {
        // Configure a thread pool >1 to allow overlaps
        Scheduler scheduler = SchedulerUtils.createScheduler(3);

        JobDetail job = newJob(OverlappingJob.class)
                .withIdentity("overlapJob", "demo")
                .build();

        Trigger trigger = newTrigger()
                .withIdentity("every2s", "demo")
                .startNow()
                .withSchedule(simpleSchedule()
                        .withIntervalInSeconds(2)
                        .repeatForever()
                        .withMisfireHandlingInstructionNextWithExistingCount())
                .build();

        try {
            scheduler.scheduleJob(job, trigger);
            scheduler.start();
            // Let it run ~16 seconds so you can see overlaps
            Thread.sleep(16000);
        } finally {
            SchedulerUtils.shutdownQuietly(scheduler);
        }
    }
}
