package com.example;

import com.example.bamlclient.ApiClient;
import com.example.bamlclient.ApiException;
import com.example.bamlclient.Configuration;
import com.example.bamlclient.api.DefaultApi;
import com.example.bamlclient.model.*;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import org.springframework.stereotype.Service;

/**
 * Advanced BAML Features Demo Service
 * 
 * This service demonstrates advanced BAML capabilities including:
 * - Streaming responses
 * - Function composition
 * - LLM tool usage
 * - Error recovery with retries
 * - Performance monitoring
 * - Caching mechanisms
 */
@Service
public class AdvancedBamlService {
    
    private final DefaultApi defaultApi;
    private final ExecutorService executorService;
    private final Map<String, Object> cache = new HashMap<>();
    
    public AdvancedBamlService() {
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        this.defaultApi = new DefaultApi(defaultClient);
        this.executorService = Executors.newFixedThreadPool(10);
    }
    
    // Constructor for testing
    public AdvancedBamlService(DefaultApi defaultApi) {
        this.defaultApi = defaultApi;
        this.executorService = Executors.newFixedThreadPool(10);
    }
    
    /**
     * Streaming BAML response example
     */
    public CompletableFuture<StreamingResponse> streamingChat(String prompt) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Simulate streaming response processing
                // Note: This is a demonstration - actual streaming requires BAML streaming support
                StreamingResponse response = new StreamingResponse();
                response.setSessionId("stream_" + System.currentTimeMillis());
                
                // Process prompt with simulated streaming chunks
                String[] chunks = processStreamingChunks(prompt);
                for (String chunk : chunks) {
                    response.addChunk(chunk);
                    // Simulate streaming delay
                    try {
                        Thread.sleep(100); // 100ms per chunk
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                
                response.setComplete(true);
                return response;
                
            } catch (Exception e) {
                StreamingResponse errorResponse = new StreamingResponse();
                errorResponse.setError("Streaming failed: " + e.getMessage());
                return errorResponse;
            }
        }, executorService);
    }
    
    /**
     * Function composition example - chaining multiple BAML functions
     */
    public CompletableFuture<ComposedResponse> composeFunctions(String input) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ComposedResponse response = new ComposedResponse();
                
                // Step 1: Extract information using resume function
                ExtractResumeRequest resumeRequest = new ExtractResumeRequest();
                resumeRequest.setResume(input);
                Resume resume = defaultApi.extractResume(resumeRequest);
                
                // Step 2: Generate greeting based on extracted name
                SayHelloRequest helloRequest = new SayHelloRequest();
                helloRequest.setName(resume.getName());
                
                SayHelloRequest1 helloRequest1 = new SayHelloRequest1();
                helloRequest1.setReq(helloRequest);
                
                SayHelloResponse helloResponse = defaultApi.sayHello(helloRequest1);
                
                // Step 3: Compose final response
                response.setResumeData(resume);
                response.setGreetingMessage(helloResponse.getMessage());
                response.setSuccess(true);
                
                return response;
                
            } catch (ApiException e) {
                ComposedResponse errorResponse = new ComposedResponse();
                errorResponse.setSuccess(false);
                errorResponse.setError("Function composition failed: " + e.getMessage());
                return errorResponse;
            }
        }, executorService);
    }
    
    /**
     * LLM Tool Use example - simulate calling external tools
     */
    public CompletableFuture<ToolUseResponse> demonstrateToolUse(String query) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ToolUseResponse response = new ToolUseResponse();
                response.setQuery(query);
                response.setSessionId("tool_" + System.currentTimeMillis());
                
                // Simulate tool calling
                List<ToolCall> toolCalls = new ArrayList<>();
                
                // Tool 1: Weather check
                if (query.toLowerCase().contains("weather")) {
                    ToolCall weatherTool = new ToolCall();
                    weatherTool.setToolName("get_weather");
                    weatherTool.setParameters(Map.of("location", "San Francisco"));
                    weatherTool.setResult("Sunny, 72°F");
                    toolCalls.add(weatherTool);
                }
                
                // Tool 2: Calculator
                if (query.toLowerCase().contains("calculate")) {
                    ToolCall calcTool = new ToolCall();
                    calcTool.setToolName("calculator");
                    calcTool.setParameters(Map.of("expression", "2 + 2"));
                    calcTool.setResult("4");
                    toolCalls.add(calcTool);
                }
                
                // Tool 3: Search
                if (query.toLowerCase().contains("search")) {
                    ToolCall searchTool = new ToolCall();
                    searchTool.setToolName("web_search");
                    searchTool.setParameters(Map.of("query", query.replace("search", "").trim()));
                    searchTool.setResult("Found 5 relevant results");
                    toolCalls.add(searchTool);
                }
                
                response.setToolCalls(toolCalls);
                response.setSuccess(true);
                
                return response;
                
            } catch (Exception e) {
                ToolUseResponse errorResponse = new ToolUseResponse();
                errorResponse.setSuccess(false);
                errorResponse.setError("Tool use failed: " + e.getMessage());
                return errorResponse;
            }
        }, executorService);
    }
    
    /**
     * RAG (Retrieval-Augmented Generation) example
     */
    public CompletableFuture<RAGResponse> demonstrateRAG(String query) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                RAGResponse response = new RAGResponse();
                response.setQuery(query);
                
                // Step 1: Retrieve relevant documents (simulated)
                List<String> retrievedDocs = retrieveRelevantDocuments(query);
                response.setRetrievedDocuments(retrievedDocs);
                
                // Step 2: Generate context-aware response
                String context = buildContext(query, retrievedDocs);
                
                // Step 3: Use BAML to generate response with context
                SayHelloRequest contextRequest = new SayHelloRequest();
                contextRequest.setName("Context-aware Assistant");
                
                SayHelloRequest1 contextRequest1 = new SayHelloRequest1();
                contextRequest1.setReq(contextRequest);
                
                SayHelloResponse contextResponse = defaultApi.sayHello(contextRequest1);
                
                response.setContextualResponse(contextResponse.getMessage());
                response.setSuccess(true);
                
                return response;
                
            } catch (Exception e) {
                RAGResponse errorResponse = new RAGResponse();
                errorResponse.setSuccess(false);
                errorResponse.setError("RAG demonstration failed: " + e.getMessage());
                return errorResponse;
            }
        }, executorService);
    }
    
    /**
     * Caching example for BAML responses
     */
    public CompletableFuture<CachedResponse> getCachedOrCompute(String cacheKey, String prompt) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Check cache first
                if (cache.containsKey(cacheKey)) {
                    CachedResponse cachedResponse = new CachedResponse();
                    cachedResponse.setData(cache.get(cacheKey));
                    cachedResponse.setFromCache(true);
                    cachedResponse.setCacheHit(true);
                    return cachedResponse;
                }
                
                // Compute and cache result
                SayHelloRequest request = new SayHelloRequest();
                request.setName(prompt);
                
                SayHelloRequest1 request1 = new SayHelloRequest1();
                request1.setReq(request);
                
                SayHelloResponse result = defaultApi.sayHello(request1);
                
                // Cache the result
                cache.put(cacheKey, result.getMessage());
                
                CachedResponse computedResponse = new CachedResponse();
                computedResponse.setData(result.getMessage());
                computedResponse.setFromCache(false);
                computedResponse.setCacheHit(false);
                computedResponse.setSuccess(true);
                
                return computedResponse;
                
            } catch (Exception e) {
                CachedResponse errorResponse = new CachedResponse();
                errorResponse.setSuccess(false);
                errorResponse.setError("Cache operation failed: " + e.getMessage());
                return errorResponse;
            }
        }, executorService);
    }
    
    /**
     * Error recovery with retry mechanism
     */
    public CompletableFuture<ResilientResponse> executeWithRetry(String name, int maxRetries) {
        return CompletableFuture.supplyAsync(() -> {
            int attempt = 0;
            Exception lastException = null;
            
            while (attempt < maxRetries) {
                try {
                    SayHelloRequest request = new SayHelloRequest();
                    request.setName(name + " (attempt " + (attempt + 1) + ")");
                    
                    SayHelloRequest1 request1 = new SayHelloRequest1();
                    request1.setReq(request);
                    
                    SayHelloResponse response = defaultApi.sayHello(request1);
                    
                    ResilientResponse successResponse = new ResilientResponse();
                    successResponse.setData(response.getMessage());
                    successResponse.setSuccess(true);
                    successResponse.setAttempts(attempt + 1);
                    
                    return successResponse;
                    
                } catch (ApiException e) {
                    lastException = e;
                    attempt++;
                    
                    if (attempt < maxRetries) {
                        // Wait before retry
                        try {
                            Thread.sleep(1000 * attempt); // Exponential backoff
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
            }
            
            // All retries failed
            ResilientResponse failureResponse = new ResilientResponse();
            failureResponse.setSuccess(false);
            failureResponse.setError("All " + maxRetries + " attempts failed: " + lastException.getMessage());
            failureResponse.setAttempts(maxRetries);
            
            return failureResponse;
        }, executorService);
    }
    
    // Helper methods
    private String[] processStreamingChunks(String prompt) {
        // Simulate breaking response into chunks for streaming
        String[] words = prompt.split(" ");
        String[] chunks = new String[words.length];
        
        for (int i = 0; i < words.length; i++) {
            if (i % 3 == 0) { // Group words in chunks of 3
                chunks[i] = String.join(" ", java.util.Arrays.copyOfRange(words, i, Math.min(i + 3, words.length)));
            }
        }
        
        return chunks;
    }
    
    private List<String> retrieveRelevantDocuments(String query) {
        // Simulate document retrieval for RAG
        List<String> docs = new ArrayList<>();
        docs.add("Document 1: " + query + " related information");
        docs.add("Document 2: Additional context about " + query);
        docs.add("Document 3: Background information");
        return docs;
    }
    
    private String buildContext(String query, List<String> docs) {
        return "Context: Query='" + query + "', Docs=" + String.join(", ", docs);
    }
    
    /**
     * Performance monitoring
     */
    public PerformanceMetrics getPerformanceMetrics() {
        PerformanceMetrics metrics = new PerformanceMetrics();
        metrics.setTotalRequests(cache.size());
        metrics.setCacheHitRate(calculateCacheHitRate());
        metrics.setActiveThreads(((java.util.concurrent.ThreadPoolExecutor) executorService).getActiveCount());
        metrics.setQueueSize(((java.util.concurrent.ThreadPoolExecutor) executorService).getQueue().size());
        return metrics;
    }
    
    private double calculateCacheHitRate() {
        // Simulate cache hit rate calculation
        return cache.size() > 0 ? 0.75 : 0.0; // 75% hit rate simulation
    }
    
    public void shutdown() {
        executorService.shutdown();
    }
    
    // Response classes
    public static class StreamingResponse {
        private String sessionId;
        private List<String> chunks = new ArrayList<>();
        private boolean complete = false;
        private String error;
        
        // Getters and setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        public List<String> getChunks() { return chunks; }
        public void addChunk(String chunk) { this.chunks.add(chunk); }
        public boolean isComplete() { return complete; }
        public void setComplete(boolean complete) { this.complete = complete; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
    
    public static class ComposedResponse {
        private boolean success;
        private String error;
        private Resume resumeData;
        private String greetingMessage;
        
        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public Resume getResumeData() { return resumeData; }
        public void setResumeData(Resume resumeData) { this.resumeData = resumeData; }
        public String getGreetingMessage() { return greetingMessage; }
        public void setGreetingMessage(String greetingMessage) { this.greetingMessage = greetingMessage; }
    }
    
    public static class ToolUseResponse {
        private boolean success;
        private String error;
        private String query;
        private String sessionId;
        private List<ToolCall> toolCalls = new ArrayList<>();
        
        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public String getQuery() { return query; }
        public void setQuery(String query) { this.query = query; }
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        public List<ToolCall> getToolCalls() { return toolCalls; }
        public void setToolCalls(List<ToolCall> toolCalls) { this.toolCalls = toolCalls; }
    }
    
    public static class ToolCall {
        private String toolName;
        private Map<String, Object> parameters;
        private String result;
        
        // Getters and setters
        public String getToolName() { return toolName; }
        public void setToolName(String toolName) { this.toolName = toolName; }
        public Map<String, Object> getParameters() { return parameters; }
        public void setParameters(Map<String, Object> parameters) { this.parameters = parameters; }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
    }
    
    public static class RAGResponse {
        private boolean success;
        private String error;
        private String query;
        private List<String> retrievedDocuments;
        private String contextualResponse;
        
        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public String getQuery() { return query; }
        public void setQuery(String query) { this.query = query; }
        public List<String> getRetrievedDocuments() { return retrievedDocuments; }
        public void setRetrievedDocuments(List<String> retrievedDocuments) { this.retrievedDocuments = retrievedDocuments; }
        public String getContextualResponse() { return contextualResponse; }
        public void setContextualResponse(String contextualResponse) { this.contextualResponse = contextualResponse; }
    }
    
    public static class CachedResponse {
        private boolean success;
        private String error;
        private Object data;
        private boolean fromCache;
        private boolean cacheHit;
        
        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
        public boolean isFromCache() { return fromCache; }
        public void setFromCache(boolean fromCache) { this.fromCache = fromCache; }
        public boolean isCacheHit() { return cacheHit; }
        public void setCacheHit(boolean cacheHit) { this.cacheHit = cacheHit; }
    }
    
    public static class ResilientResponse {
        private boolean success;
        private String error;
        private Object data;
        private int attempts;
        
        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
        public int getAttempts() { return attempts; }
        public void setAttempts(int attempts) { this.attempts = attempts; }
    }
    
    public static class PerformanceMetrics {
        private int totalRequests;
        private double cacheHitRate;
        private int activeThreads;
        private int queueSize;
        
        // Getters and setters
        public int getTotalRequests() { return totalRequests; }
        public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }
        public double getCacheHitRate() { return cacheHitRate; }
        public void setCacheHitRate(double cacheHitRate) { this.cacheHitRate = cacheHitRate; }
        public int getActiveThreads() { return activeThreads; }
        public void setActiveThreads(int activeThreads) { this.activeThreads = activeThreads; }
        public int getQueueSize() { return queueSize; }
        public void setQueueSize(int queueSize) { this.queueSize = queueSize; }
    }
}