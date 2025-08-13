package com.example.queuetokenmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application Class
 * 
 * This is the entry point of our Queue-Token Management System.
 * The @SpringBootApplication annotation tells Spring Boot that this is the main class
 * and automatically configures the application context, component scanning, and auto-configuration.
 */
@SpringBootApplication
public class QueueTokenManagementApplication {

    /**
     * Main method - the starting point of the application
     * SpringApplication.run() starts the embedded web server and loads the Spring context
     */
    public static void main(String[] args) {
        SpringApplication.run(QueueTokenManagementApplication.class, args);
        System.out.println("🚀 Queue-Token Management System is running!");
        System.out.println("📱 API Documentation: http://localhost:8080/swagger-ui.html");
        System.out.println("🔗 Health Check: http://localhost:8080/actuator/health");
    }
}
