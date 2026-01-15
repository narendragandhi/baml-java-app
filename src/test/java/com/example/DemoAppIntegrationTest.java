package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the complete BAML Demo Application
 */
@SpringBootTest
class DemoAppIntegrationTest {
    
    private MockMvc mockMvc;
    
    @BeforeEach
    void setUp(WebApplicationContext webApplicationContext) {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }
    
    @Test
    void testApplicationContextLoads() {
        // Test that the Spring Boot application context loads successfully
        // This basic test ensures all beans are properly configured
        org.junit.jupiter.api.Assertions.assertNotNull(mockMvc);
    }
    
    @Test
    void testDemoAppCreation() {
        // Test that DemoApp can be instantiated
        DemoApp demoApp = new DemoApp();
        org.junit.jupiter.api.Assertions.assertNotNull(demoApp);
    }
    
    @Test
    void testResumeExtractorCreation() {
        // Test that ResumeExtractor can be instantiated
        ResumeExtractor extractor = new ResumeExtractor();
        org.junit.jupiter.api.Assertions.assertNotNull(extractor);
    }
    
    @Test
    void testFileProcessingServiceCreation() {
        // Test that FileProcessingService can be instantiated
        FileProcessingService service = new FileProcessingService();
        org.junit.jupiter.api.Assertions.assertNotNull(service);
    }
}