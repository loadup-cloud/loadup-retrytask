package com.github.loadup.retrytask.scheduler.quartz;

import com.github.loadup.retrytask.scheduler.api.RetryTaskPuller;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

/**
 * Quartz job for retry tasks.
 */
@Component
public class RetryTaskQuartzJob extends QuartzJobBean {

    private RetryTaskPuller retryTaskPuller;

    @Autowired
    public void setRetryTaskPuller(RetryTaskPuller retryTaskPuller) {
        this.retryTaskPuller = retryTaskPuller;
    }

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        retryTaskPuller.pullAndExecute();
    }
}
