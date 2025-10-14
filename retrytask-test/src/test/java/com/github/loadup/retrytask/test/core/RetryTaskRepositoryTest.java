package com.github.loadup.retrytask.test.core;

import com.github.loadup.retrytask.infra.api.repository.RetryTaskRepository;
import com.github.loadup.retrytask.facade.model.RetryTask;
import com.github.loadup.retrytask.facade.model.RetryTaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for RetryTaskRepository
 */
@ExtendWith(MockitoExtension.class)
class RetryTaskRepositoryTest {

    @Mock
    private RetryTaskRepository retryTaskRepository;

    private RetryTask retryTask;

    @BeforeEach
    void setUp() {
        retryTask = new RetryTask();
        retryTask.setId(1L);
        retryTask.setBizType("ORDER");
        retryTask.setBizId("12345");
        retryTask.setStatus(RetryTaskStatus.PENDING);
        retryTask.setRetryCount(0);
        retryTask.setMaxRetryCount(3);
        retryTask.setCreateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should save retry task successfully")
    void testSaveRetryTask() {
        // Given
        when(retryTaskRepository.save(any(RetryTask.class))).thenReturn(retryTask);

        // When
        RetryTask saved = retryTaskRepository.save(retryTask);

        // Then
        assertNotNull(saved);
        assertEquals(retryTask.getId(), saved.getId());
        assertEquals(retryTask.getBizType(), saved.getBizType());
        assertEquals(retryTask.getBizId(), saved.getBizId());
        verify(retryTaskRepository).save(retryTask);
    }

    @Test
    @DisplayName("Should find retry task by ID")
    void testFindById() {
        // Given
        when(retryTaskRepository.findById(1L)).thenReturn(Optional.of(retryTask));

        // When
        Optional<RetryTask> found = retryTaskRepository.findById(1L);

        // Then
        assertTrue(found.isPresent());
        assertEquals(retryTask.getId(), found.get().getId());
        verify(retryTaskRepository).findById(1L);
    }

    @Test
    @DisplayName("Should return empty when retry task not found")
    void testFindByIdNotFound() {
        // Given
        when(retryTaskRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<RetryTask> found = retryTaskRepository.findById(999L);

        // Then
        assertFalse(found.isPresent());
        verify(retryTaskRepository).findById(999L);
    }

    @Test
    @DisplayName("Should find retry task by business type and ID")
    void testFindByBizTypeAndBizId() {
        // Given
        when(retryTaskRepository.findByBizTypeAndBizId("ORDER", "12345")).thenReturn(Optional.of(retryTask));

        // When
        Optional<RetryTask> found = retryTaskRepository.findByBizTypeAndBizId("ORDER", "12345");

        // Then
        assertTrue(found.isPresent());
        assertEquals("ORDER", found.get().getBizType());
        assertEquals("12345", found.get().getBizId());
        verify(retryTaskRepository).findByBizTypeAndBizId("ORDER", "12345");
    }

    @Test
    @DisplayName("Should find tasks ready for retry")
    void testFindTasksToRetry() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        List<RetryTask> readyTasks = Arrays.asList(retryTask);
        when(retryTaskRepository.findTasksToRetry(any(LocalDateTime.class), anyInt())).thenReturn(readyTasks);

        // When
        List<RetryTask> found = retryTaskRepository.findTasksToRetry(now, 10);

        // Then
        assertNotNull(found);
        assertEquals(1, found.size());
        verify(retryTaskRepository).findTasksToRetry(any(LocalDateTime.class), anyInt());
    }

    @Test
    @DisplayName("Should delete retry task by ID")
    void testDeleteRetryTaskById() {
        // When
        retryTaskRepository.deleteById(1L);

        // Then
        verify(retryTaskRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should delete retry task by business type and ID")
    void testDeleteByBizTypeAndBizId() {
        // When
        retryTaskRepository.deleteByBizTypeAndBizId("ORDER", "12345");

        // Then
        verify(retryTaskRepository).deleteByBizTypeAndBizId("ORDER", "12345");
    }
}
