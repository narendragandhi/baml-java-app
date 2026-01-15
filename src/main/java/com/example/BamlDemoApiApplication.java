package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot Application for BAML Demo REST API
 * 
 * This application provides a REST API wrapper around BAML functions
 * for easy integration and demonstration purposes.
 */
@SpringBootApplication
public class BamlDemoApiApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BamlDemoApiApplication.class, args);
    }
}