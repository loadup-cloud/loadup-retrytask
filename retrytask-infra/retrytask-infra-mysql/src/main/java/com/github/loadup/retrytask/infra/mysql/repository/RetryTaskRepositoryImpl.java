package com.github.loadup.retrytask.infra.mysql.repository;

import com.github.loadup.retrytask.facade.model.RetryTask;
import com.github.loadup.retrytask.facade.model.RetryTaskStatus;
import com.github.loadup.retrytask.infra.api.repository.RetryTaskRepository;
import com.github.loadup.retrytask.infra.mysql.mapper.RetryTaskDOMapper;
import com.github.loadup.retrytask.infra.mysql.model.RetryTaskDO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The default implementation of the {@link RetryTaskRepository}.
 */
@Component
public class RetryTaskRepositoryImpl implements RetryTaskRepository {

    private final RetryTaskDORepository dboRepository;

    @Autowired
    public RetryTaskRepositoryImpl(RetryTaskDORepository dboRepository) {
        this.dboRepository = dboRepository;
    }

    @Override
    public RetryTask save(RetryTask task) {
        RetryTaskDO dbo = RetryTaskDOMapper.toDbo(task);
        RetryTaskDO savedDbo = dboRepository.save(dbo);
        return RetryTaskDOMapper.toDomain(savedDbo);
    }

    @Override
    public Optional<RetryTask> findByBizTypeAndBizId(String bizType, String bizId) {
        return dboRepository.findByBizTypeAndBizId(bizType, bizId)
                .map(RetryTaskDOMapper::toDomain);
    }

    @Override
    public void deleteByBizTypeAndBizId(String bizType, String bizId) {
        dboRepository.deleteByBizTypeAndBizId(bizType, bizId);
    }

    @Override
    public List<RetryTask> findTasksToRetry(LocalDateTime nextRetryTime, int limit) {
        return dboRepository.findTasksToRetry(
                        nextRetryTime, RetryTaskStatus.PENDING, PageRequest.of(0, limit))
                .stream()
                .map(RetryTaskDOMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<RetryTask> findById(Long id) {
        return dboRepository.findById(id)
                .map(RetryTaskDOMapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        dboRepository.deleteById(id);
    }
}
