package com.github.loadup.retrytask.infra.mysql.config;

import com.github.loadup.retrytask.infra.api.repository.RetryTaskRepository;
import com.github.loadup.retrytask.infra.mysql.converter.PriorityToStringConverter;
import com.github.loadup.retrytask.infra.mysql.converter.StringToPriorityConverter;
import com.github.loadup.retrytask.infra.mysql.repository.RetryTaskDORepository;
import com.github.loadup.retrytask.infra.mysql.repository.RetryTaskRepositoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jdbc.core.convert.JdbcCustomConversions;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;

import java.util.Arrays;

import org.springframework.context.annotation.Primary;

@Configuration
public class RetryTaskInfraConfiguration extends AbstractJdbcConfiguration {

    @Bean
    @Primary
    public RetryTaskRepository retryTaskRepository(RetryTaskDORepository retryTaskDORepository) {
        return new RetryTaskRepositoryImpl(retryTaskDORepository);
    }

    @Override
    public JdbcCustomConversions jdbcCustomConversions() {
        return new JdbcCustomConversions(Arrays.asList(
                new PriorityToStringConverter(),
                new StringToPriorityConverter()
        ));
    }
}
