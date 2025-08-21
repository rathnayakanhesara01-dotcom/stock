package com.pahanaedu.billing.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Configuration for asynchronous processing
 */
@Configuration
@EnableAsync
public class AsyncConfig {
    // Async configuration is handled by Spring Boot auto-configuration
    // with properties defined in application.properties
}