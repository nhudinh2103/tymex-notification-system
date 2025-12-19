package com.tymex.notification.application;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for the Notification System.
 */
@SpringBootApplication(scanBasePackages = "com.tymex.notification")
public class NotificationSystemApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(NotificationSystemApplication.class, args);
    }
}
