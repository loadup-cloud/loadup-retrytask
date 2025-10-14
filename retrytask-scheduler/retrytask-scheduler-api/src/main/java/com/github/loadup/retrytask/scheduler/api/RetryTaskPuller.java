package com.github.loadup.retrytask.scheduler.api;

import com.github.loadup.retrytask.core.RetryTaskExecutor;
import com.github.loadup.retrytask.core.RetryTaskService;
import com.github.loadup.retrytask.facade.model.RetryTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Pulls and executes retry tasks.
 */
@Component
public class RetryTaskPuller {

    private static final Logger logger = LoggerFactory.getLogger(RetryTaskPuller.class);

    private final RetryTaskService retryTaskService;
    private final RetryTaskExecutor retryTaskExecutor;

    @Autowired
    public RetryTaskPuller(RetryTaskService retryTaskService, RetryTaskExecutor retryTaskExecutor) {
        this.retryTaskService = retryTaskService;
        this.retryTaskExecutor = retryTaskExecutor;
    }

    public void pullAndExecute() {
        logger.debug("Start pulling retry tasks...");
        // This should be configurable
        List<RetryTask> tasks = retryTaskService.pullTasks(10);
        if (tasks.isEmpty()) {
            logger.debug("No retry tasks to pull.");
            return;
        }

        logger.info("Pulled {} retry tasks.", tasks.size());
        for (RetryTask task : tasks) {
            retryTaskExecutor.execute(task);
        }
    }
}
