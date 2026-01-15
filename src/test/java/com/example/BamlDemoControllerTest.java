package com.example;

import com.example.bamlclient.ApiException;
import com.example.bamlclient.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for BamlDemoController
 */
@WebMvcTest(BamlDemoController.class)
class BamlDemoControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private com.example.bamlclient.api.DefaultApi mockDefaultApi;
    
    @Test
    void testHealth() throws Exception {
        mockMvc.perform(get("/api/v1/baml/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("healthy"))
                .andExpect(jsonPath("$.service").value("BAML Demo API"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }
    
    @Test
    void testGetConfig() throws Exception {
        mockMvc.perform(get("/api/v1/baml/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("BAML Demo API"))
                .andExpect(jsonPath("$.version").value("1.0.0"));
    }
    
    @Test
    void testSayHello_Success() throws Exception {
        // Arrange
        SayHelloResponse mockResponse = new SayHelloResponse();
        mockResponse.setMessage("Hello Alice!");
        
        when(mockDefaultApi.sayHello(any(SayHelloRequest1.class))).thenReturn(mockResponse);
        
        // Act & Assert
        mockMvc.perform(post("/api/v1/baml/hello")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Alice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Hello Alice!"));
        
        verify(mockDefaultApi, times(1)).sayHello(any(SayHelloRequest1.class));
    }
    
    @Test
    void testSayHello_BamlApiError() throws Exception {
        // Arrange
        when(mockDefaultApi.sayHello(any(SayHelloRequest1.class)))
            .thenThrow(new ApiException(500, "BAML server error"));
        
        // Act & Assert
        mockMvc.perform(post("/api/v1/baml/hello")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Alice\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("BAML API call failed"))
                .andExpect(jsonPath("$.statusCode").value(500));
    }
    
    @Test
    void testSayHello_ValidationError() throws Exception {
        // Act & Assert - Missing name field
        mockMvc.perform(post("/api/v1/baml/hello")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testExtractResume_Success() throws Exception {
        // Arrange
        Resume mockResume = new Resume();
        mockResume.setName("John Doe");
        mockResume.setEmail("john@example.com");
        mockResume.setExperience(Arrays.asList("Software Engineer at Tech Corp"));
        mockResume.setSkills(Arrays.asList("Java", "Python", "React"));
        
        when(mockDefaultApi.extractResume(any(ExtractResumeRequest.class))).thenReturn(mockResume);
        
        // Act & Assert
        mockMvc.perform(post("/api/v1/baml/resume/extract")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"resumeText\":\"John Doe\\nSoftware Engineer\\nEmail: john@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.resume.name").value("John Doe"))
                .andExpect(jsonPath("$.resume.email").value("john@example.com"));
        
        verify(mockDefaultApi, times(1)).extractResume(any(ExtractResumeRequest.class));
    }
    
    @Test
    void testExtractResume_EmptyResume() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/v1/baml/resume/extract")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"resumeText\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Invalid input"));
    }
    
    @Test
    void testExtractResumeFromFile_Success() throws Exception {
        // Arrange
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "resume.txt", 
            "text/plain", 
            "John Doe\nSoftware Engineer\njohn@example.com".getBytes()
        );
        
        Resume mockResume = new Resume();
        mockResume.setName("John Doe");
        mockResume.setEmail("john@example.com");
        
        when(mockDefaultApi.extractResume(any(ExtractResumeRequest.class))).thenReturn(mockResume);
        
        // Act & Assert
        mockMvc.perform(multipart("/api/v1/baml/resume/extract/file")
                .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.filename").value("resume.txt"))
                .andExpect(jsonPath("$.fileSize").value(file.getSize()))
                .andExpect(jsonPath("$.resume.name").value("John Doe"));
    }
    
    @Test
    void testExtractResumeFromFile_EmptyFile() throws Exception {
        // Arrange
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "empty.txt", 
            "text/plain", 
            "".getBytes()
        );
        
        // Act & Assert
        mockMvc.perform(multipart("/api/v1/baml/resume/extract/file")
                .file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("File is empty"));
    }
    
    @Test
    void testBatchHello_Success() throws Exception {
        // Arrange
        List<String> names = Arrays.asList("Alice", "Bob", "Charlie");
        
        for (String name : names) {
            SayHelloResponse response = new SayHelloResponse();
            response.setMessage("Hello " + name + "!");
            when(mockDefaultApi.sayHello(argThat(request -> 
                request.getReq().getName().equals(name)))).thenReturn(response);
        }
        
        // Act & Assert
        mockMvc.perform(post("/api/v1/baml/batch/hello")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"names\":[\"Alice\",\"Bob\",\"Charlie\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.processed").value(3))
                .andExpect(jsonPath("$.results").isArray())
                .andExpect(jsonPath("$.results[0].name").value("Alice"))
                .andExpect(jsonPath("$.results[0].success").value(true))
                .andExpect(jsonPath("$.results[0].message").value("Hello Alice!"));
        
        verify(mockDefaultApi, times(3)).sayHello(any(SayHelloRequest1.class));
    }
    
    @Test
    void testBatchHello_MixedResults() throws Exception {
        // Arrange
        when(mockDefaultApi.sayHello(argThat(request -> 
            request.getReq().getName().equals("Alice"))))
            .thenReturn(new SayHelloResponse().message("Hello Alice!"));
        
        when(mockDefaultApi.sayHello(argThat(request -> 
            request.getReq().getName().equals("Bob"))))
            .thenThrow(new ApiException(500, "Server error"));
        
        // Act & Assert
        mockMvc.perform(post("/api/v1/baml/batch/hello")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"names\":[\"Alice\",\"Bob\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.processed").value(2))
                .andExpect(jsonPath("$.results[0].success").value(true))
                .andExpect(jsonPath("$.results[1].success").value(false));
    }
}