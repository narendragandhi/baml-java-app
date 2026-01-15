package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simple unit tests for DemoApp
 */
class DemoAppTest {
    
    @Test
    void testDemoAppCreation() {
        // Test that DemoApp can be instantiated
        DemoApp demoApp = new DemoApp();
        assertNotNull(demoApp);
    }
    
    @Test
    void testDemoAppCreationWithNullScanner() {
        // Test that DemoApp can be instantiated with null parameters
        assertDoesNotThrow(() -> new DemoApp(null, null));
    }
}