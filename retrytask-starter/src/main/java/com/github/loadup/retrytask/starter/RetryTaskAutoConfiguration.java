package com.github.loadup.retrytask.starter;

import com.github.loadup.retrytask.core.config.RetryTaskProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration for the retry task module.
 */
@Configuration
@EnableConfigurationProperties(RetryTaskProperties.class)
@ComponentScan(basePackages = "com.github.loadup.retrytask")
public class RetryTaskAutoConfiguration {
}
