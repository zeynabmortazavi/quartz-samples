package org.example;

import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.PersistJobDataAfterExecution;
import org.springframework.scheduling.quartz.QuartzJobBean;

/**
 * DailyReportJob
 * A Quartz job managed by Spring that generates a daily report.
 * It tracks run count via JobDataMap and prevents overlapping executions.
 */
@DisallowConcurrentExecution
@PersistJobDataAfterExecution
public class DailyReportJob extends QuartzJobBean {

    private final ReportService reportService;

    public DailyReportJob(ReportService reportService) {
        this.reportService = reportService;
    }

    @Override
    protected void executeInternal(JobExecutionContext ctx) {
        // IMPORTANT: update the JobDetail's JobDataMap (not the merged map)
        // so @PersistJobDataAfterExecution can write changes back for next run.
        JobDataMap jobData = ctx.getJobDetail().getJobDataMap();
        int count = jobData.getIntValue("runCount");
        jobData.put("runCount", count + 1);

        reportService.generateDailyReport();
        System.out.println("DailyReportJob run #" + (count + 1));
    }
}
