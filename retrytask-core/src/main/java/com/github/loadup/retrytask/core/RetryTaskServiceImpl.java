package com.github.loadup.retrytask.core;

import com.github.loadup.retrytask.core.config.RetryTaskProperties;
import com.github.loadup.retrytask.facade.model.Priority;
import com.github.loadup.retrytask.facade.model.RetryTask;
import com.github.loadup.retrytask.facade.model.RetryTaskStatus;
import com.github.loadup.retrytask.facade.request.RetryTaskRegisterRequest;
import com.github.loadup.retrytask.infra.api.repository.RetryTaskRepository;
import com.github.loadup.retrytask.notify.api.RetryTaskNotifier;
import com.github.loadup.retrytask.notify.api.RetryTaskNotifierRegistry;
import com.github.loadup.retrytask.strategy.RetryStrategy;
import com.github.loadup.retrytask.strategy.RetryStrategyRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * The default implementation of the {@link RetryTaskService}.
 */
@Service
public class RetryTaskServiceImpl implements RetryTaskService {
    private final RetryTaskRepository retryTaskRepository;
    private final RetryTaskNotifierRegistry retryTaskNotifierRegistry;
    private final RetryStrategyRegistry retryStrategyRegistry;
    private final RetryTaskProperties retryTaskProperties;

    @Autowired
    public RetryTaskServiceImpl(RetryTaskRepository retryTaskRepository,
                                RetryTaskNotifierRegistry retryTaskNotifierRegistry,
                                RetryStrategyRegistry retryStrategyRegistry,
                                RetryTaskProperties retryTaskProperties) {
        this.retryTaskRepository = retryTaskRepository;
        this.retryTaskNotifierRegistry = retryTaskNotifierRegistry;
        this.retryStrategyRegistry = retryStrategyRegistry;
        this.retryTaskProperties = retryTaskProperties;
    }

    @Override
    @Transactional
    public Long register(RetryTaskRegisterRequest request) {
        RetryTask task = new RetryTask();
        task.setBizType(request.getBizType());
        task.setBizId(request.getBizId());
        task.setRetryCount(0);

        RetryTaskProperties.BizTypeConfig config = Optional.ofNullable(retryTaskProperties.getBizTypes())
                .map(bizTypes -> bizTypes.get(request.getBizType()))
                .orElse(new RetryTaskProperties.BizTypeConfig());

        // Determine priority: Request > Config > Default
        Priority priority = request.getPriority();
        if (priority == null) {
            priority = "H".equals(config.getPriority()) ? Priority.HIGH : Priority.LOW;
        }
        task.setPriority(priority);

        task.setMaxRetryCount(config.getMaxRetryCount());
        task.setNextRetryTime(LocalDateTime.now());
        task.setStatus(RetryTaskStatus.PENDING);
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        RetryTask savedTask = retryTaskRepository.save(task);
        return savedTask.getId();
    }

    @Override
    @Transactional
    public void delete(String bizType, String bizId) {
        retryTaskRepository.deleteByBizTypeAndBizId(bizType, bizId);
    }

    @Override
    @Transactional
    public void reset(String bizType, String bizId) {
        retryTaskRepository.findByBizTypeAndBizId(bizType, bizId).ifPresent(task -> {
            task.setRetryCount(0);
            task.setNextRetryTime(LocalDateTime.now());
            task.setStatus(RetryTaskStatus.PENDING);
            task.setUpdateTime(LocalDateTime.now());
            retryTaskRepository.save(task);
        });
    }

    @Override
    public List<RetryTask> pullTasks(int batchSize) {
        return retryTaskRepository.findTasksToRetry(LocalDateTime.now(), batchSize);
    }

    @Override
    @Transactional
    public void markSuccess(Long taskId) {
        retryTaskRepository.deleteById(taskId);
    }

    @Override
    @Transactional
    public void markFailure(Long taskId, String reason) {
        retryTaskRepository.findById(taskId).ifPresent(task -> {
            task.setRetryCount(task.getRetryCount() + 1);
            task.setLastFailureReason(reason);

            RetryTaskProperties.BizTypeConfig config = Optional.ofNullable(retryTaskProperties.getBizTypes())
                    .map(bizTypes -> bizTypes.get(task.getBizType()))
                    .orElse(new RetryTaskProperties.BizTypeConfig());

            if (task.getRetryCount() >= config.getMaxRetryCount()) {
                task.setStatus(RetryTaskStatus.FAILURE);
                RetryTaskNotifier notifier = retryTaskNotifierRegistry.getNotifier(config.getNotifier());
                if (notifier != null) {
                    notifier.notify(task);
                } else {
                    // Fallback to default log notifier
                    retryTaskNotifierRegistry.getNotifier("log").notify(task);
                }
            } else {
                RetryStrategy strategy = retryStrategyRegistry.getStrategy(config.getStrategy());
                if (strategy == null) {
                    strategy = retryStrategyRegistry.getStrategy("fixed"); // Fallback to default
                }
                task.setNextRetryTime(strategy.nextRetryTime(task));
            }
            task.setUpdateTime(LocalDateTime.now());
            retryTaskRepository.save(task);
        });
    }
}
