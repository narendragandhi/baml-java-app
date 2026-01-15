package com.example;

import com.example.bamlclient.ApiClient;
import com.example.bamlclient.ApiException;
import com.example.bamlclient.Configuration;
import com.example.bamlclient.api.DefaultApi;
import com.example.bamlclient.model.*;
import org.apache.commons.lang3.StringUtils;

import java.util.Scanner;
import java.util.InputMismatchException;

/**
 * Interactive Demo Application for BAML Java Integration
 * 
 * This application provides a menu-driven interface to demonstrate
 * various BAML functions including SayHello and Resume extraction.
 */
public class DemoApp {
    
    private final DefaultApi defaultApi;
    private final Scanner scanner;
    
    // Constructor for dependency injection, used for testing
    public DemoApp(DefaultApi defaultApi, Scanner scanner) {
        this.defaultApi = defaultApi;
        this.scanner = scanner;
    }
    
    // Default constructor for production use
    public DemoApp() {
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        // The BAML dev server usually runs on port 2024 by default.
        // If your BAML server is running on a different address/port, uncomment and set it here.
        // defaultClient.setBasePath("http://localhost:2024");
        this.defaultApi = new DefaultApi(defaultClient);
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Main interactive menu loop
     */
    public void run() {
        System.out.println("=================================");
        System.out.println("🚀 BAML Java Demo Application");
        System.out.println("=================================");
        System.out.println("Welcome to the BAML Java Integration Demo!");
        System.out.println();
        
        while (true) {
            printMenu();
            int choice = getMenuChoice();
            
            switch (choice) {
                case 1:
                    demonstrateSayHello();
                    break;
                case 2:
                    demonstrateResumeExtraction();
                    break;
                case 3:
                    demonstrateFileProcessing();
                    break;
                case 4:
                    demonstrateBatchProcessing();
                    break;
case 5:
                    showConfiguration();
                    break;
                case 6:
                    demonstrateAdvancedBamlFeatures();
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
            
            System.out.println();
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }
    }
    
    /**
     * Print the main menu options
     */
    private void printMenu() {
        System.out.println("\n📋 Please choose a demo option:");
        System.out.println("1. 🗣️  Say Hello Demo - Basic BAML function");
        System.out.println("2. 📄 Resume Extraction Demo - Extract data from resume text");
        System.out.println("3. 📁 File Processing Demo - Process different file types");
        System.out.println("4. 🔄 Batch Processing Demo - Process multiple items");
        System.out.println("5. 🚀 Advanced BAML Features - Streaming, Composition, Tools");
        System.out.println("6. ⚙️  Configuration - Show current settings");
        System.out.println("0. 🚪 Exit");
        System.out.print("\nEnter your choice (0-5): ");
    }
    
    /**
     * Get user menu choice with validation
     */
    private int getMenuChoice() {
        try {
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            return choice;
        } catch (InputMismatchException e) {
            scanner.nextLine(); // Clear invalid input
            return -1;
        }
    }
    
    /**
     * Demo 1: Say Hello Function
     */
    private void demonstrateSayHello() {
        System.out.println("\n🗣️  Say Hello Demo");
        System.out.println("==================");
        System.out.println("This demo calls the BAML SayHello function with a custom name.");
        System.out.println();
        
        System.out.print("Enter your name: ");
        String name = scanner.nextLine().trim();
        
        if (StringUtils.isEmpty(name)) {
            name = "World";
        }
        
        try {
            SayHelloRequest helloRequest = new SayHelloRequest();
            helloRequest.setName(name);
            
            SayHelloRequest1 request = new SayHelloRequest1();
            request.setReq(helloRequest);
            
            System.out.println("🔄 Calling BAML SayHello function...");
            SayHelloResponse result = defaultApi.sayHello(request);
            
            System.out.println("✅ Success!");
            System.out.println("📤 BAML Response: " + result.getMessage());
            
        } catch (ApiException e) {
            System.err.println("❌ Exception when calling DefaultApi#sayHello");
            System.err.println("Status code: " + e.getCode());
            System.err.println("Reason: " + e.getResponseBody());
            if (e.getResponseBody() != null && e.getResponseBody().contains("connect")) {
                System.err.println("💡 Hint: Make sure the BAML dev server is running on port 2024");
            }
        }
    }
    
    /**
     * Demo 2: Resume Extraction
     */
    private void demonstrateResumeExtraction() {
        ResumeExtractor extractor = new ResumeExtractor(defaultApi);
        extractor.runInteractiveDemo();
    }
    
    /**
     * Demo 3: File Processing
     */
    private void demonstrateFileProcessing() {
        System.out.println("\n📁 File Processing Demo");
        System.out.println("=======================");
        System.out.println("This demo shows how to process different file types with BAML.");
        System.out.println();
        
        System.out.println("Select file type to process:");
        System.out.println("1. 📄 Text File");
        System.out.println("2. 🖼️  Image File");
        System.out.println("3. 📋 PDF File");
        System.out.println("4. 🎵 Audio File");
        System.out.println("5. 🎥 Video File");
        System.out.print("Enter choice (1-5): ");
        
        int fileChoice = getMenuChoice();
        
        switch (fileChoice) {
            case 1:
                processTextFile();
                break;
            case 2:
                processImageFile();
                break;
            case 3:
                processPdfFile();
                break;
            case 4:
                processAudioFile();
                break;
            case 5:
                processVideoFile();
                break;
            default:
                System.out.println("❌ Invalid file type selected.");
        }
    }
    
    /**
     * Demo 4: Batch Processing
     */
    private void demonstrateBatchProcessing() {
        System.out.println("\n🔄 Batch Processing Demo");
        System.out.println("========================");
        System.out.println("This demo processes multiple items in sequence.");
        System.out.println();
        
        System.out.print("How many names to process? (1-5): ");
        int count = getMenuChoice();
        
        if (count < 1 || count > 5) {
            System.out.println("❌ Invalid count. Using 3.");
            count = 3;
        }
        
        System.out.println("🔄 Processing " + count + " names...");
        
        for (int i = 1; i <= count; i++) {
            try {
                SayHelloRequest helloRequest = new SayHelloRequest();
                helloRequest.setName("User" + i);
                
                SayHelloRequest1 request = new SayHelloRequest1();
                request.setReq(helloRequest);
                
                SayHelloResponse result = defaultApi.sayHello(request);
                System.out.println("   " + i + ". " + result.getMessage());
                
            } catch (ApiException e) {
                System.err.println("   ❌ Error processing User" + i + ": " + e.getResponseBody());
            }
        }
        
        System.out.println("✅ Batch processing completed!");
    }
    
    /**
     * Show current configuration
     */
    private void showConfiguration() {
        System.out.println("\n⚙️  Configuration");
        System.out.println("================");
        System.out.println("Base Path: " + Configuration.getDefaultApiClient().getBasePath());
        // Note: getUserAgent() method not available in generated client
        // System.out.println("User-Agent: " + Configuration.getDefaultApiClient().getUserAgent());
        System.out.println();
        System.out.println("💡 To change the BAML server address:");
        System.out.println("   1. Edit the App.java file");
        System.out.println("   2. Uncomment and modify the setBasePath line");
        System.out.println("   3. Recompile and run the application");
    }
    
    // File processing methods
    private void processTextFile() {
        System.out.println("\n📄 Text File Processing Demo");
        System.out.println("=============================");
        System.out.println("This demo demonstrates text file analysis with BAML.");
        System.out.println();
        
        FileProcessingService.ProcessingOptions options = new FileProcessingService.ProcessingOptions();
        options.setExtractResume(true);
        
        System.out.print("Enter text content (or press Enter for sample): ");
        String content = scanner.nextLine().trim();
        
        if (content.isEmpty()) {
            content = "This is a sample text file containing information about John Doe's professional experience.\n" +
                      "John has 5 years of experience in software development.\n" +
                      "Skills: Java, Python, React, AWS\n" +
                      "Contact: john.doe@example.com";
            System.out.println("Using sample content...");
        }
        
        FileProcessingService processor = new FileProcessingService();
        FileProcessingService.FileProcessingResult result = processor.processTextFile(content, options);
        
        if (result.isSuccess()) {
            System.out.println("✅ Text processing completed!");
            System.out.println("📄 Words: " + result.getWordCount());
            System.out.println("📝 Characters: " + result.getCharacterCount());
            if (result.getResumeData() != null) {
                System.out.println("👤 Resume data extracted: " + result.getResumeData().getName());
            }
        } else {
            System.out.println("❌ Error: " + result.getError());
        }
    }
    
    private void processImageFile() {
        System.out.println("\n🖼️  Image File Processing Demo");
        System.out.println("================================");
        System.out.println("This demo demonstrates image file analysis with BAML.");
        System.out.println("Note: File upload simulation - in real implementation, you would upload actual image files.");
        System.out.println();
        
        System.out.println("🖼️  Image processing capabilities:");
        System.out.println("   • Image format detection");
        System.out.println("   • Resume extraction from images (with OCR)");
        System.out.println("   • Image content analysis");
        System.out.println("   • Base64 encoding for BAML API");
        System.out.println();
        System.out.println("For this demo, image processing requires actual file uploads.");
        System.out.println("Please use the REST API endpoint: POST /api/v1/baml/files/process");
    }
    
    private void processPdfFile() {
        System.out.println("\n📋 PDF File Processing Demo");
        System.out.println("============================");
        System.out.println("This demo demonstrates PDF document analysis with BAML.");
        System.out.println();
        
        System.out.println("📋 PDF processing capabilities:");
        System.out.println("   • Text extraction from PDF");
        System.out.println("   • Resume parsing from PDF documents");
        System.out.println("   • Document structure analysis");
        System.out.println("   • Base64 encoding for BAML API");
        System.out.println();
        System.out.println("For this demo, PDF processing requires actual file uploads.");
        System.out.println("Please use the REST API endpoint: POST /api/v1/baml/files/process");
    }
    
    private void processAudioFile() {
        System.out.println("\n🎵 Audio File Processing Demo");
        System.out.println("===============================");
        System.out.println("This demo demonstrates audio transcription with BAML.");
        System.out.println();
        
        System.out.println("🎵 Audio processing capabilities:");
        System.out.println("   • Audio format detection");
        System.out.println("   • Speech-to-text transcription");
        System.out.println("   • Audio content analysis");
        System.out.println("   • Base64 encoding for BAML API");
        System.out.println();
        System.out.println("Supported formats: MP3, WAV, M4A, FLAC");
        System.out.println("For this demo, audio processing requires actual file uploads.");
        System.out.println("Please use the REST API endpoint: POST /api/v1/baml/files/process");
    }
    
    private void processVideoFile() {
        System.out.println("\n🎥 Video File Processing Demo");
        System.out.println("===============================");
        System.out.println("This demo demonstrates video analysis with BAML.");
        System.out.println();
        
        System.out.println("🎥 Video processing capabilities:");
        System.out.println("   • Video format detection");
        System.out.println("   • Video content analysis");
        System.out.println("   • Frame extraction and analysis");
        System.out.println("   • Base64 encoding for BAML API");
        System.out.println();
        System.out.println("Supported formats: MP4, AVI, MOV, MKV");
        System.out.println("For this demo, video processing requires actual file uploads.");
        System.out.println("Please use the REST API endpoint: POST /api/v1/baml/files/process");
    }
    
    /**
     * Main method - entry point for the demo application
     */
    public static void main(String[] args) {
        DemoApp demo = new DemoApp();
        demo.run();
    }
}