package org.example;

import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.Trigger;

import static org.quartz.JobBuilder.newJob;
import static org.quartz.SimpleScheduleBuilder.simpleSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

/**
 * StatefulJobDemo
 * Demonstrates using a stateful job that does not overlap and
 * persists run counters between executions.
 */
public class StatefulJobDemo {
    public static void main(String[] args) throws Exception {
        Scheduler scheduler = SchedulerUtils.createScheduler(3);

        JobDetail job = newJob(StatefulJob.class)
                .withIdentity("statefulJob", "demo")
                .usingJobData("count", 0) // initial state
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
            Thread.sleep(16000);
        } finally {
            SchedulerUtils.shutdownQuietly(scheduler);
        }
    }
}
