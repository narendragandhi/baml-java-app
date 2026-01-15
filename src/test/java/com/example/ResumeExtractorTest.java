package com.example;

import com.example.bamlclient.api.DefaultApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test class for ResumeExtractor
 */
@ExtendWith(MockitoExtension.class)
class ResumeExtractorTest {
    
    @Mock
    private DefaultApi mockDefaultApi;
    
    private ResumeExtractor resumeExtractor;
    
    @BeforeEach
    void setUp() {
        resumeExtractor = new ResumeExtractor(mockDefaultApi);
    }
    
    @Test
    void testExtractFromText_Success() throws Exception {
        // Arrange
        String resumeText = "John Doe\nSoftware Engineer\nEmail: john@example.com";
        com.example.bamlclient.model.Resume mockResume = new com.example.bamlclient.model.Resume();
        mockResume.setName("John Doe");
        mockResume.setEmail("john@example.com");
        
        when(mockDefaultApi.extractResume(any())).thenReturn(mockResume);
        
        // Act
        com.example.bamlclient.model.Resume result = resumeExtractor.extractFromText(resumeText);
        
        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        verify(mockDefaultApi, times(1)).extractResume(any());
    }
    
    @Test
    void testExtractFromText_EmptyText() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            resumeExtractor.extractFromText("");
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            resumeExtractor.extractFromText(null);
        });
    }
    
    @Test
    void testConstructor() {
        // Test default constructor
        ResumeExtractor extractor = new ResumeExtractor();
        assertNotNull(extractor);
        
        // Test dependency injection constructor
        ResumeExtractor extractorWithDI = new ResumeExtractor(mockDefaultApi);
        assertNotNull(extractorWithDI);
    }
}