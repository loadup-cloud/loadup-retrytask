package com.loadup.retrytask.infra.mysql.model;

import com.loadup.retrytask.facade.model.Priority;
import com.loadup.retrytask.facade.model.RetryTaskStatus;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * Represents a retry task entity in the database.
 */
@Data
@Table("retry_task")
public class RetryTaskDO {

    @Id
    private Long id;

    private String bizType;

    private String bizId;

    private Integer retryCount;

    private Integer maxRetryCount;

    private LocalDateTime nextRetryTime;

    private RetryTaskStatus status;

    private Priority priority;

    private String lastFailureReason;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
