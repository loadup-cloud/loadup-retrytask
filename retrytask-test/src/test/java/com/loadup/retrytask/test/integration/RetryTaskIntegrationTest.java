package com.loadup.retrytask.test.integration;

import com.loadup.retrytask.facade.RetryTaskFacade;
import com.loadup.retrytask.facade.model.RetryTask;
import com.loadup.retrytask.facade.request.RetryTaskRegisterRequest;
import com.loadup.retrytask.infra.api.repository.RetryTaskRepository;
import com.loadup.retrytask.starter.RetryTaskAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the retry task framework
 */
@Testcontainers
@SpringBootTest(classes = RetryTaskAutoConfiguration.class)
@Transactional
class RetryTaskIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0.26");

    @Autowired
    private RetryTaskFacade retryTaskFacade;

    @Autowired
    private RetryTaskRepository retryTaskRepository;

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Test
    @DisplayName("Should register a new retry task and save it to the database")
    void testRegisterAndVerifyTask() {
        // Given
        RetryTaskRegisterRequest request = createValidRequest("ORDER-001");

        // When
        Long taskId = retryTaskFacade.register(request);

        // Then
        assertNotNull(taskId);
        Optional<RetryTask> savedTask = retryTaskRepository.findById(taskId);
        assertTrue(savedTask.isPresent());
        assertEquals(request.getBizType(), savedTask.get().getBizType());
        assertEquals(request.getBizId(), savedTask.get().getBizId());
    }

    @Test
    @DisplayName("Should delete a retry task from the database")
    void testDeleteRetryTask() {
        // Given
        RetryTaskRegisterRequest request = createValidRequest("ORDER-002");
        Long taskId = retryTaskFacade.register(request);
        assertTrue(retryTaskRepository.findById(taskId).isPresent());

        // When
        retryTaskFacade.delete(request.getBizType(), request.getBizId());

        // Then
        assertFalse(retryTaskRepository.findById(taskId).isPresent());
    }

    @Test
    @DisplayName("Should reset a retry task's count and status")
    void testResetRetryTask() {
        // Given
        RetryTaskRegisterRequest request = createValidRequest("ORDER-003");
        Long taskId = retryTaskFacade.register(request);
        RetryTask task = retryTaskRepository.findById(taskId).orElseThrow();
        task.setRetryCount(5);
        retryTaskRepository.save(task);

        // When
        retryTaskFacade.reset(request.getBizType(), request.getBizId());

        // Then
        RetryTask resetTask = retryTaskRepository.findById(taskId).orElseThrow();
        assertEquals(0, resetTask.getRetryCount());
        assertEquals(com.loadup.retrytask.facade.model.RetryTaskStatus.PENDING, resetTask.getStatus());
    }

    private RetryTaskRegisterRequest createValidRequest(String bizId) {
        RetryTaskRegisterRequest request = new RetryTaskRegisterRequest();
        request.setBizType("ORDER");
        request.setBizId(bizId);
        return request;
    }
}
