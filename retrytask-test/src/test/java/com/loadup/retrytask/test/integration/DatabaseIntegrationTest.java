package com.loadup.retrytask.test.integration;

import com.loadup.retrytask.starter.RetryTaskAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Database integration tests using Testcontainers
 */
@Testcontainers
@SpringBootTest(classes = RetryTaskAutoConfiguration.class)
class DatabaseIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0.26");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Test
    @DisplayName("Should connect to MySQL container successfully")
    void testDatabaseConnection() {
        assertTrue(mysql.isRunning());
    }

    @Test
    @DisplayName("Should have created the retry_task table")
    void testRetryTaskTableExists() {
        // When
        Integer result = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ? AND table_name = 'retry_task'", Integer.class, mysql.getDatabaseName());

        // Then
        assertNotNull(result);
        assertEquals(1, result, "The retry_task table should exist in the database");
    }
}
