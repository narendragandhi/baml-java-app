package com.example;

import com.example.bamlclient.ApiClient;
import com.example.bamlclient.ApiException;
import com.example.bamlclient.Configuration;
import com.example.bamlclient.api.DefaultApi;
import com.example.bamlclient.model.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for BAML Demo API
 * 
 * This controller provides REST endpoints to interact with BAML functions
 * including SayHello and Resume extraction capabilities.
 */
@RestController
@RequestMapping("/api/v1/baml")
@CrossOrigin(origins = "*")
public class BamlDemoController {
    
    private final DefaultApi defaultApi;
    private final ResumeExtractor resumeExtractor;
    
    public BamlDemoController() {
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        // Configure BAML server endpoint
        // defaultClient.setBasePath("http://localhost:2024");
        this.defaultApi = new DefaultApi(defaultClient);
        this.resumeExtractor = new ResumeExtractor(defaultApi);
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "healthy");
        response.put("service", "BAML Demo API");
        response.put("version", "1.0.0");
        return ResponseEntity.ok(response);
    }
    
    /**
     * Say Hello endpoint
     * 
     * @param request Request containing name
     * @return Greeting message
     */
    @PostMapping("/hello")
    public ResponseEntity<Map<String, Object>> sayHello(@Valid @RequestBody HelloRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            SayHelloRequest helloRequest = new SayHelloRequest();
            helloRequest.setName(request.getName());
            
            SayHelloRequest1 apiRequest = new SayHelloRequest1();
            apiRequest.setReq(helloRequest);
            
            SayHelloResponse result = defaultApi.sayHello(apiRequest);
            
            response.put("success", true);
            response.put("message", result.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(response);
            
        } catch (ApiException e) {
            response.put("success", false);
            response.put("error", "BAML API call failed");
            response.put("statusCode", e.getCode());
            response.put("message", e.getResponseBody());
            
            return ResponseEntity.status(500).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Internal server error");
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Extract resume from text endpoint
     * 
     * @param request Request containing resume text
     * @return Extracted resume information
     */
    @PostMapping("/resume/extract")
    public ResponseEntity<Map<String, Object>> extractResume(@Valid @RequestBody ResumeExtractionRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Resume resume = resumeExtractor.extractFromText(request.getResumeText());
            
            response.put("success", true);
            response.put("resume", resume);
            response.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(response);
            
        } catch (ApiException e) {
            response.put("success", false);
            response.put("error", "BAML API call failed");
            response.put("statusCode", e.getCode());
            response.put("message", e.getResponseBody());
            
            return ResponseEntity.status(500).body(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("error", "Invalid input");
            response.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Internal server error");
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Extract resume from file endpoint
     * 
     * @param file Multipart file containing resume data
     * @return Extracted resume information
     */
    @PostMapping("/resume/extract/file")
    public ResponseEntity<Map<String, Object>> extractResumeFromFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (file.isEmpty()) {
                response.put("success", false);
                response.put("error", "File is empty");
                return ResponseEntity.badRequest().body(response);
            }
            
            String content = new String(file.getBytes());
            Resume resume = resumeExtractor.extractFromText(content);
            
            response.put("success", true);
            response.put("resume", resume);
            response.put("filename", file.getOriginalFilename());
            response.put("fileSize", file.getSize());
            response.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(response);
            
        } catch (ApiException e) {
            response.put("success", false);
            response.put("error", "BAML API call failed");
            response.put("statusCode", e.getCode());
            response.put("message", e.getResponseBody());
            
            return ResponseEntity.status(500).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "File processing error");
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Batch processing endpoint for multiple names
     * 
     * @param request Request containing list of names
     * @return List of greeting messages
     */
    @PostMapping("/batch/hello")
    public ResponseEntity<Map<String, Object>> batchHello(@Valid @RequestBody BatchHelloRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<String> names = request.getNames();
            List<Map<String, Object>> results = names.stream()
                .map(name -> {
                    Map<String, Object> result = new HashMap<>();
                    try {
                        SayHelloRequest helloRequest = new SayHelloRequest();
                        helloRequest.setName(name);
                        
                        SayHelloRequest1 apiRequest = new SayHelloRequest1();
                        apiRequest.setReq(helloRequest);
                        
                        SayHelloResponse apiResponse = defaultApi.sayHello(apiRequest);
                        
                        result.put("name", name);
                        result.put("success", true);
                        result.put("message", apiResponse.getMessage());
                        
                    } catch (Exception e) {
                        result.put("name", name);
                        result.put("success", false);
                        result.put("error", e.getMessage());
                    }
                    return result;
                })
                .toList();
            
            response.put("success", true);
            response.put("results", results);
            response.put("processed", results.size());
            response.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Batch processing failed");
            response.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * Get configuration information
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getConfig() {
        Map<String, String> config = new HashMap<>();
        config.put("basePath", Configuration.getDefaultApiClient().getBasePath());
        // Note: getUserAgent() method not available in generated client
        // config.put("userAgent", Configuration.getDefaultApiClient().getUserAgent());
        config.put("service", "BAML Demo API");
        config.put("version", "1.0.0");
        
        return ResponseEntity.ok(config);
    }
    
    // Request DTOs
    public static class HelloRequest {
        private String name;
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
    
    public static class ResumeExtractionRequest {
        private String resumeText;
        
        public String getResumeText() { return resumeText; }
        public void setResumeText(String resumeText) { this.resumeText = resumeText; }
    }
    
    public static class BatchHelloRequest {
        private List<String> names;
        
        public List<String> getNames() { return names; }
        public void setNames(List<String> names) { this.names = names; }
    }
}