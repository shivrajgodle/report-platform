package com.shiv.report_platform.report.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Type-safe binding for the "export-service" block in application.yml.
 * Better than scattering @Value("${...}") strings: one place, validated at startup.
 */
@ConfigurationProperties(prefix = "export-service")
public record ExportClientProperties(String baseUrl, Duration connectTimeout, Duration readTimeout) {
}
