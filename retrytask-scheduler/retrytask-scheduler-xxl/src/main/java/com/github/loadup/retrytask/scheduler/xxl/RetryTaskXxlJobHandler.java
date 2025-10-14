package com.github.loadup.retrytask.scheduler.xxl;

import com.github.loadup.retrytask.scheduler.api.RetryTaskPuller;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * XXL-Job handler for retry tasks.
 */
@Component
public class RetryTaskXxlJobHandler {

    private final RetryTaskPuller retryTaskPuller;

    @Autowired
    public RetryTaskXxlJobHandler(RetryTaskPuller retryTaskPuller) {
        this.retryTaskPuller = retryTaskPuller;
    }

    @XxlJob("retryTaskHandler")
    public void execute() {
        retryTaskPuller.pullAndExecute();
    }
}
