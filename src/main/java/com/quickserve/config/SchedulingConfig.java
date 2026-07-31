package com.quickserve.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables Spring's @Scheduled annotation processing.
 * Required for RatingsBatchJob nightly cron.
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
