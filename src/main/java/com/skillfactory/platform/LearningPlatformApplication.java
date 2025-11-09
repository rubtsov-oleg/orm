package com.skillfactory.platform;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LearningPlatformApplication {

    private static final Logger logger = LoggerFactory.getLogger(LearningPlatformApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Learning Platform Application...");
        SpringApplication.run(LearningPlatformApplication.class, args);
        logger.info("Learning Platform Application started successfully!");
    }
}
