package com.loadup.retrytask.test.config;

import com.loadup.retrytask.starter.RetryTaskAutoConfiguration;
import com.loadup.retrytask.core.config.RetryTaskProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureJdbc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {RetryTaskAutoConfiguration.class, RetryTaskConfigurationTest.TestConfig.class})
@AutoConfigureJdbc
@TestPropertySource(properties = {
        "spring.autoconfigure.exclude=com.loadup.retrytask.infra.mysql.config.RetryTaskInfraMysqlConfiguration,org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
})
class RetryTaskConfigurationTest {

    @Autowired
    private RetryTaskProperties retryTaskProperties;

    @Test
    void testRetryTaskPropertiesLoading() {
        assertNotNull(retryTaskProperties);
        assertEquals(2, retryTaskProperties.getBizTypes().size());
    }

    @Test
    void testOrderBizTypeConfiguration() {
        RetryTaskProperties.BizTypeConfig orderConfig = retryTaskProperties.getBizTypes().get("ORDER");
        assertNotNull(orderConfig);
        assertEquals("exponential", orderConfig.getStrategy());
        assertEquals(5, orderConfig.getMaxRetryCount());
        assertEquals("webhook", orderConfig.getNotifier());
        assertEquals("H", orderConfig.getPriority());
    }

    @Test
    void testPaymentBizTypeConfiguration() {
        RetryTaskProperties.BizTypeConfig paymentConfig = retryTaskProperties.getBizTypes().get("PAYMENT");
        assertNotNull(paymentConfig);
        assertEquals("fixed", paymentConfig.getStrategy());
        assertEquals(3, paymentConfig.getMaxRetryCount());
    }

    @Test
    void testDefaultPropertyValues() {
        RetryTaskProperties.BizTypeConfig defaultConfig = retryTaskProperties.getBizTypes().get("DEFAULT");
        assertNull(defaultConfig);
    }

    @TestConfiguration
    static class TestConfig {

        @Bean
        public DataSource dataSource() {
            return new EmbeddedDatabaseBuilder()
                    .setType(EmbeddedDatabaseType.H2)
                    .addScript("classpath:schema-h2.sql")
                    .build();
        }

        @Bean
        public NamedParameterJdbcOperations namedParameterJdbcOperations(DataSource dataSource) {
            return new NamedParameterJdbcTemplate(dataSource);
        }

        @Bean
        public PlatformTransactionManager transactionManager(DataSource dataSource) {
            return new DataSourceTransactionManager(dataSource);
        }
    }
}
