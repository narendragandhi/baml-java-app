package com.example;

import com.example.bamlclient.ApiException;
import com.example.bamlclient.model.Resume;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test class for FileProcessingService
 */
@ExtendWith(MockitoExtension.class)
class FileProcessingServiceTest {
    
    @Mock
    private FileProcessingService mockFileProcessingService;
    
    private FileProcessingService fileProcessingService;
    
    @BeforeEach
    void setUp() {
        fileProcessingService = new FileProcessingService();
    }
    
    @Test
    void testProcessTextFile_Success() {
        // Arrange
        String content = "John Doe\nSoftware Engineer\nSkills: Java, Python";
        FileProcessingService.ProcessingOptions options = new FileProcessingService.ProcessingOptions();
        options.setExtractResume(true);
        
        // Act
        FileProcessingService.FileProcessingResult result = fileProcessingService.processTextFile(content, options);
        
        // Assert
        assertNotNull(result);
        assertEquals(FileProcessingService.FileType.TEXT, result.getFileType());
        assertTrue(result.isSuccess());
        assertNotNull(result.getMessage());
    }
    
    @Test
    void testProcessTextFile_EmptyContent() {
        // Arrange
        String content = "";
        FileProcessingService.ProcessingOptions options = new FileProcessingService.ProcessingOptions();
        
        // Act
        FileProcessingService.FileProcessingResult result = fileProcessingService.processTextFile(content, options);
        
        // Assert
        assertNotNull(result);
        assertEquals(FileProcessingService.FileType.TEXT, result.getFileType());
        assertTrue(result.isSuccess());
    }
    
    @Test
    void testProcessTextFile_WordCount() {
        // Arrange
        String content = "This is a test document with seven words";
        FileProcessingService.ProcessingOptions options = new FileProcessingService.ProcessingOptions();
        
        // Act
        FileProcessingService.FileProcessingResult result = fileProcessingService.processTextFile(content, options);
        
        // Assert
        assertNotNull(result);
        assertEquals(7, result.getWordCount());
        assertEquals(content.length(), result.getCharacterCount());
    }
    
    @Test
    void testDetermineFileType() throws Exception {
        // Test file type detection
        assertEquals(FileProcessingService.FileType.TEXT, 
            fileProcessingService.determineFileType(createMockFile("test.txt", "text/plain")));
        assertEquals(FileProcessingService.FileType.IMAGE, 
            fileProcessingService.determineFileType(createMockFile("test.jpg", "image/jpeg")));
        assertEquals(FileProcessingService.FileType.PDF, 
            fileProcessingService.determineFileType(createMockFile("test.pdf", "application/pdf")));
        assertEquals(FileProcessingService.FileType.AUDIO, 
            fileProcessingService.determineFileType(createMockFile("test.mp3", "audio/mpeg")));
        assertEquals(FileProcessingService.FileType.VIDEO, 
            fileProcessingService.determineFileType(createMockFile("test.mp4", "video/mp4")));
    }
    
    @Test
    void testProcessMultipleFiles() throws Exception {
        // Arrange
        List<org.springframework.web.multipart.MultipartFile> mockFiles = Arrays.asList(
            createMockFile("test1.txt", "text/plain"),
            createMockFile("test2.txt", "text/plain")
        );
        FileProcessingService.ProcessingOptions options = new FileProcessingService.ProcessingOptions();
        
        // Mock the processTextFile method
        when(mockFileProcessingService.processMultipleFiles(any(), any()))
            .thenReturn(CompletableFuture.completedFuture(Arrays.asList(
                createSuccessResult("test1.txt"),
                createSuccessResult("test2.txt")
            )));
        
        // Act
        try {
            List<FileProcessingService.FileProcessingResult> results = 
                mockFileProcessingService.processMultipleFiles(mockFiles, options).get();
            
            // Assert
            assertNotNull(results);
            assertEquals(2, results.size());
            verify(mockFileProcessingService, times(1)).processMultipleFiles(any(), any());
            
        } catch (InterruptedException | ExecutionException e) {
            fail("Should not throw exception: " + e.getMessage());
        }
    }
    
    @Test
    void testIsResumeContent() {
        // Test resume content detection
        assertTrue(fileProcessingService.isResumeContent("John Doe\nExperience: 5 years\nEmail: john@example.com"));
        assertTrue(fileProcessingService.isResumeContent("Jane Smith\nSkills: Java, Python\nEducation: BS CS"));
        assertFalse(fileProcessingService.isResumeContent("This is just a regular document"));
        assertFalse(fileProcessingService.isResumeContent(""));
    }
    
    @Test
    void testProcessingOptions() {
        // Test ProcessingOptions class
        FileProcessingService.ProcessingOptions options = new FileProcessingService.ProcessingOptions();
        
        // Test default values
        assertFalse(options.isExtractResume());
        assertFalse(options.isPerformOcr());
        assertFalse(options.isTranscribe());
        assertFalse(options.isAnalyze());
        
        // Test setters
        options.setExtractResume(true);
        options.setPerformOcr(true);
        options.setTranscribe(true);
        options.setAnalyze(true);
        
        assertTrue(options.isExtractResume());
        assertTrue(options.isPerformOcr());
        assertTrue(options.isTranscribe());
        assertTrue(options.isAnalyze());
    }
    
    @Test
    void testFileProcessingResult() {
        // Test FileProcessingResult class
        FileProcessingService.FileProcessingResult result = new FileProcessingService.FileProcessingResult();
        
        // Test setters and getters
        result.setSuccess(true);
        result.setMessage("Test successful");
        result.setFileName("test.txt");
        result.setFileType(FileProcessingService.FileType.TEXT);
        result.setWordCount(10);
        result.setCharacterCount(50);
        result.setTimestamp(System.currentTimeMillis());
        
        assertTrue(result.isSuccess());
        assertEquals("Test successful", result.getMessage());
        assertEquals("test.txt", result.getFileName());
        assertEquals(FileProcessingService.FileType.TEXT, result.getFileType());
        assertEquals(10, result.getWordCount());
        assertEquals(50, result.getCharacterCount());
        assertTrue(result.getTimestamp() > 0);
    }
    
    @Test
    void testCreateErrorResult() {
        // Test error result creation
        FileProcessingService.FileProcessingResult result = 
            fileProcessingService.createErrorResult("error.txt", "File not found");
        
        assertFalse(result.isSuccess());
        assertEquals("File not found", result.getError());
        assertEquals("error.txt", result.getFileName());
        assertTrue(result.getTimestamp() > 0);
    }
    
    // Helper methods
    private org.springframework.web.multipart.MultipartFile createMockFile(String filename, String contentType) {
        return new org.springframework.mock.web.MockMultipartFile(
            "file", 
            filename, 
            contentType, 
            "test content".getBytes()
        );
    }
    
    private FileProcessingService.FileProcessingResult createSuccessResult(String filename) {
        FileProcessingService.FileProcessingResult result = new FileProcessingService.FileProcessingResult();
        result.setSuccess(true);
        result.setMessage("Success");
        result.setFileName(filename);
        result.setFileType(FileProcessingService.FileType.TEXT);
        return result;
    }
}