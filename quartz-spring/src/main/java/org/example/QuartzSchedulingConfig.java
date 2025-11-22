package org.example;

import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.quartz.JobBuilder.newJob;
import static org.quartz.CronScheduleBuilder.cronSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

/**
 * QuartzSchedulingConfig
 * Defines Quartz JobDetail and sample triggers within a Spring Boot app.
 * Demonstrates both SimpleTrigger and CronTrigger styles.
 */
@Configuration
public class QuartzSchedulingConfig {
    // --- JobDetail (what) ---
    @Bean
    public JobDetail dailyReportJobDetail() {
        return newJob(DailyReportJob.class)
                .withIdentity("dailyReportJob", "reports")
                .usingJobData("runCount", 0)  // initial state
                .storeDurably()               // job can exist without an active trigger
                .build();
    }

    // --- CronTrigger (when) #1: every day at 01:00 ---
    @Bean
    public Trigger dailyReportTrigger(JobDetail dailyReportJobDetail) {
        return newTrigger()
                .forJob(dailyReportJobDetail)
                .withIdentity("dailyReportTrigger", "reports")
                .withSchedule(
                        cronSchedule("0 0 1 * * ?")         // 01:00 every day
                                .withMisfireHandlingInstructionFireAndProceed()
                )
                .build();
    }

    // --- SimpleTrigger (when) #2: every 5s for demo ---
    @Bean
    public Trigger demoEvery5sTrigger(JobDetail dailyReportJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(dailyReportJobDetail)
                .withIdentity("every5s", "reports")
                .startNow()
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(5)
                        .repeatForever())
                .build();
    }
}
