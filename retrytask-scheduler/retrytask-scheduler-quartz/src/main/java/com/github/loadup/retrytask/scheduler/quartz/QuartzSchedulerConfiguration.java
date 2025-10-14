package com.github.loadup.retrytask.scheduler.quartz;

import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for the Quartz scheduler.
 */
@Configuration
public class QuartzSchedulerConfiguration {

    @Bean
    public JobDetail retryTaskJobDetail() {
        return JobBuilder.newJob(RetryTaskQuartzJob.class)
                .withIdentity("retryTaskJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger retryTaskJobTrigger() {
        SimpleScheduleBuilder scheduleBuilder = SimpleScheduleBuilder.simpleSchedule()
                .withIntervalInSeconds(5) // This should be configurable
                .repeatForever();

        return TriggerBuilder.newTrigger()
                .forJob(retryTaskJobDetail())
                .withIdentity("retryTaskTrigger")
                .withSchedule(scheduleBuilder)
                .build();
    }
}
