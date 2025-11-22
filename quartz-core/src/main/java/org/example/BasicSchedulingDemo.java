package org.example;

import org.quartz.*;

import static org.quartz.CronScheduleBuilder.cronSchedule;
import static org.quartz.JobBuilder.newJob;
import static org.quartz.SimpleScheduleBuilder.simpleSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

/**
 * BasicSchedulingDemo
 * Minimal example to learn core components: Job, JobDetail, and Triggers.
 * Uses a SimpleTrigger by default; a CronTrigger is provided for comparison.
 */
public class BasicSchedulingDemo {
    public static void main(String[] args) throws SchedulerException, InterruptedException {
        /*
         * Get Scheduler
         * */
        Scheduler scheduler = SchedulerUtils.createScheduler(2);

        /*
         * Define Job
         * */
        JobDetail job = newJob(SimplePrintJob.class)
                .withIdentity("simplePrintJob", "quartzsample")
                .usingJobData("message", "Hello Quartz!")
                .build();

        /*
         *  Define Trigger
         *
         *  misfire instructions:
         * .withMisfireHandlingInstructionNextWithExistingCount()
         * .withMisfireHandlingInstructionFireNow()
         * .withMisfireHandlingInstructionNowWithExistingCount()
         * */
        Trigger simpleTrigger = newTrigger()
                .withIdentity("every2s", "demo")
                .startNow()
                .withSchedule(simpleSchedule()
                        .withIntervalInSeconds(2)
                        .withRepeatCount(4)
                        .withMisfireHandlingInstructionNextWithExistingCount())
                .endAt(DateBuilder.futureDate(1, DateBuilder.IntervalUnit.HOUR)) //expires in an hour
                .build();

        /*
         *  Define Cron Trigger
         *  Every 5 second
         *
         *  misfire instructions:
         *  .withMisfireHandlingInstructionDoNothing()
         *  .withMisfireHandlingInstructionIgnoreMisfires()
         *  .withMisfireHandlingInstructionFireAndProceed()
         */
        Trigger cronTrigger = newTrigger()
                .withIdentity("cronEvery5s", "demo")
                .startNow()
                .withSchedule(cronSchedule("0/5 * * * * ?"))
                .build();


        try {
            /*
             *  Schedule Job
             *  Schedule the simple trigger to demonstrate the basics
             * */
            scheduler.scheduleJob(job, simpleTrigger);
            //scheduler.scheduleJob(job, cronTrigger);
            /*
             * Start Scheduler
             * */
            scheduler.start();
            Thread.sleep(15000);
        } finally {
            SchedulerUtils.shutdownQuietly(scheduler);
        }
    }
}