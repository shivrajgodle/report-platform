package com.shiv.report_platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ReportPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReportPlatformApplication.class, args);
	}

}
