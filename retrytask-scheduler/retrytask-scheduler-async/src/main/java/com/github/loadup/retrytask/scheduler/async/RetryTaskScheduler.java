package com.github.loadup.retrytask.scheduler.async;

import com.github.loadup.retrytask.scheduler.api.RetryTaskPuller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * The default scheduler for retry tasks, using Spring's scheduling capabilities.
 */
@Component
public class RetryTaskScheduler {

    private final RetryTaskPuller retryTaskPuller;

    @Autowired
    public RetryTaskScheduler(RetryTaskPuller retryTaskPuller) {
        this.retryTaskPuller = retryTaskPuller;
    }

    @Scheduled(fixedRateString = "${retrytask.scheduler.async.fixedRate:5000}")
    public void schedule() {
        retryTaskPuller.pullAndExecute();
    }
}
