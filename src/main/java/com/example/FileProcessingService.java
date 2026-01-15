package com.example;

import com.example.bamlclient.ApiClient;
import com.example.bamlclient.ApiException;
import com.example.bamlclient.Configuration;
import com.example.bamlclient.api.DefaultApi;
import com.example.bamlclient.model.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * File Processing Service for BAML Java Integration
 * 
 * This service provides functionality to process different file types
 * (text, PDF, images, audio, video) using BAML functions.
 */
@Service
public class FileProcessingService {
    
    private final DefaultApi defaultApi;
    private final ResumeExtractor resumeExtractor;
    private final ExecutorService executorService;
    
    public FileProcessingService() {
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        this.defaultApi = new DefaultApi(defaultClient);
        this.resumeExtractor = new ResumeExtractor(defaultApi);
        this.executorService = Executors.newFixedThreadPool(4);
    }
    
    /**
     * Process text file content
     */
    public FileProcessingResult processTextFile(String content, ProcessingOptions options) {
        FileProcessingResult result = new FileProcessingResult();
        result.setFileType(FileType.TEXT);
        result.setTimestamp(System.currentTimeMillis());
        
        try {
            if (options.isExtractResume() && isResumeContent(content)) {
                Resume resume = resumeExtractor.extractFromText(content);
                result.setResumeData(resume);
                result.setMessage("Resume extraction completed successfully");
            } else {
                result.setMessage("Text file processed successfully");
                result.setWordCount(countWords(content));
                result.setCharacterCount(content.length());
            }
            
            result.setSuccess(true);
            
        } catch (Exception e) {
            result.setSuccess(false);
            result.setError(e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Process image file using BAML
     */
    public FileProcessingResult processImageFile(MultipartFile file, ProcessingOptions options) {
        FileProcessingResult result = new FileProcessingResult();
        result.setFileType(FileType.IMAGE);
        result.setTimestamp(System.currentTimeMillis());
        result.setFileName(file.getOriginalFilename());
        result.setFileSize(file.getSize());
        
        try {
            byte[] imageBytes = file.getBytes();
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            
            BamlImage bamlImage = new BamlImage();
BamlImageBase64 imageBase64 = new BamlImageBase64();
            imageBase64.setBase64(base64Image);
            
            BamlImage finalImage = new BamlImage();
            finalImage.setActualInstance(imageBase64);
            
            if (options.isExtractResume()) {
                // For now, we'll assume the image contains resume text
                // In a real implementation, you'd use OCR first, then extract resume data
                result.setMessage("Image processing completed (resume extraction from images not fully implemented)");
            } else {
                result.setMessage("Image file processed successfully");
                result.setImageFormat(getImageFormat(file));
            }
            
            result.setSuccess(true);
            
        } catch (IOException e) {
            result.setSuccess(false);
            result.setError("Failed to process image file: " + e.getMessage());
        } catch (Exception e) {
            result.setSuccess(false);
            result.setError("Processing failed: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Process PDF file
     */
    public FileProcessingResult processPdfFile(MultipartFile file, ProcessingOptions options) {
        FileProcessingResult result = new FileProcessingResult();
        result.setFileType(FileType.PDF);
        result.setTimestamp(System.currentTimeMillis());
        result.setFileName(file.getOriginalFilename());
        result.setFileSize(file.getSize());
        
        try {
            byte[] pdfBytes = file.getBytes();
            String base64Pdf = Base64.getEncoder().encodeToString(pdfBytes);
            
            BamlPdf bamlPdf = new BamlPdf();
BamlPdfBase64 pdfBase64 = new BamlPdfBase64();
            pdfBase64.setBase64(base64Pdf);
            
            BamlPdf finalPdf = new BamlPdf();
            finalPdf.setActualInstance(pdfBase64);
            
            if (options.isExtractResume()) {
                // For demo purposes, we'll use sample text extraction
                // In a real implementation, you'd extract text from PDF first
                result.setMessage("PDF processing completed (text extraction from PDF not fully implemented)");
            } else {
                result.setMessage("PDF file processed successfully");
            }
            
            result.setSuccess(true);
            
        } catch (IOException e) {
            result.setSuccess(false);
            result.setError("Failed to process PDF file: " + e.getMessage());
        } catch (Exception e) {
            result.setSuccess(false);
            result.setError("Processing failed: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Process audio file
     */
    public FileProcessingResult processAudioFile(MultipartFile file, ProcessingOptions options) {
        FileProcessingResult result = new FileProcessingResult();
        result.setFileType(FileType.AUDIO);
        result.setTimestamp(System.currentTimeMillis());
        result.setFileName(file.getOriginalFilename());
        result.setFileSize(file.getSize());
        
        try {
            byte[] audioBytes = file.getBytes();
            String base64Audio = Base64.getEncoder().encodeToString(audioBytes);
            
            BamlAudio bamlAudio = new BamlAudio();
BamlAudioBase64 audioBase64 = new BamlAudioBase64();
            audioBase64.setBase64(base64Audio);
            
            BamlAudio finalAudio = new BamlAudio();
            finalAudio.setActualInstance(audioBase64);
            
            result.setMessage("Audio file processed successfully (transcription not fully implemented)");
            result.setAudioFormat(getAudioFormat(file));
            result.setSuccess(true);
            
        } catch (IOException e) {
            result.setSuccess(false);
            result.setError("Failed to process audio file: " + e.getMessage());
        } catch (Exception e) {
            result.setSuccess(false);
            result.setError("Processing failed: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Process video file
     */
    public FileProcessingResult processVideoFile(MultipartFile file, ProcessingOptions options) {
        FileProcessingResult result = new FileProcessingResult();
        result.setFileType(FileType.VIDEO);
        result.setTimestamp(System.currentTimeMillis());
        result.setFileName(file.getOriginalFilename());
        result.setFileSize(file.getSize());
        
        try {
            byte[] videoBytes = file.getBytes();
            String base64Video = Base64.getEncoder().encodeToString(videoBytes);
            
            BamlVideo bamlVideo = new BamlVideo();
BamlVideoBase64 videoBase64 = new BamlVideoBase64();
            videoBase64.setBase64(base64Video);
            
            BamlVideo finalVideo = new BamlVideo();
            finalVideo.setActualInstance(videoBase64);
            
            result.setMessage("Video file processed successfully (analysis not fully implemented)");
            result.setVideoFormat(getVideoFormat(file));
            result.setSuccess(true);
            
        } catch (IOException e) {
            result.setSuccess(false);
            result.setError("Failed to process video file: " + e.getMessage());
        } catch (Exception e) {
            result.setSuccess(false);
            result.setError("Processing failed: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Process multiple files asynchronously
     */
    public CompletableFuture<List<FileProcessingResult>> processMultipleFiles(
            List<MultipartFile> files, 
            ProcessingOptions options) {
        
        List<CompletableFuture<FileProcessingResult>> futures = files.stream()
            .map(file -> CompletableFuture.supplyAsync(() -> {
                FileType fileType = determineFileType(file);
                switch (fileType) {
                    case TEXT:
                        try {
                            String content = new String(file.getBytes());
                            return processTextFile(content, options);
                        } catch (IOException e) {
                            return createErrorResult(file.getOriginalFilename(), e.getMessage());
                        }
                    case IMAGE:
                        return processImageFile(file, options);
                    case PDF:
                        return processPdfFile(file, options);
                    case AUDIO:
                        return processAudioFile(file, options);
                    case VIDEO:
                        return processVideoFile(file, options);
                    default:
                        return createErrorResult(file.getOriginalFilename(), "Unsupported file type");
                }
            }, executorService))
            .toList();
        
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenApply(v -> futures.stream()
                .map(CompletableFuture::join)
                .toList());
    }
    
    /**
     * Process files with callback for real-time updates
     */
    public void processMultipleFilesWithCallback(
            List<MultipartFile> files, 
            ProcessingOptions options,
            Consumer<FileProcessingResult> callback) {
        
        for (int i = 0; i < files.size(); i++) {
            final int index = i;
            final MultipartFile file = files.get(i);
            
            CompletableFuture.supplyAsync(() -> {
                FileType fileType = determineFileType(file);
                switch (fileType) {
                    case TEXT:
                        try {
                            String content = new String(file.getBytes());
                            return processTextFile(content, options);
                        } catch (IOException e) {
                            return createErrorResult(file.getOriginalFilename(), e.getMessage());
                        }
                    case IMAGE:
                        return processImageFile(file, options);
                    case PDF:
                        return processPdfFile(file, options);
                    case AUDIO:
                        return processAudioFile(file, options);
                    case VIDEO:
                        return processVideoFile(file, options);
                    default:
                        return createErrorResult(file.getOriginalFilename(), "Unsupported file type");
                }
            }, executorService)
            .thenAccept(result -> {
                result.setIndex(index);
                result.setTotalFiles(files.size());
                callback.accept(result);
            });
        }
    }
    
    // Helper methods
    protected FileType determineFileType(MultipartFile file) {
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename().toLowerCase();
        
        if (contentType != null) {
            if (contentType.startsWith("text/") || filename.endsWith(".txt") || filename.endsWith(".md")) {
                return FileType.TEXT;
            } else if (contentType.startsWith("image/")) {
                return FileType.IMAGE;
            } else if (contentType.equals("application/pdf")) {
                return FileType.PDF;
            } else if (contentType.startsWith("audio/")) {
                return FileType.AUDIO;
            } else if (contentType.startsWith("video/")) {
                return FileType.VIDEO;
            }
        }
        
        // Fallback to file extension
        if (filename.endsWith(".txt") || filename.endsWith(".md")) {
            return FileType.TEXT;
        } else if (filename.endsWith(".jpg") || filename.endsWith(".jpeg") || filename.endsWith(".png") || filename.endsWith(".gif")) {
            return FileType.IMAGE;
        } else if (filename.endsWith(".pdf")) {
            return FileType.PDF;
        } else if (filename.endsWith(".mp3") || filename.endsWith(".wav") || filename.endsWith(".m4a")) {
            return FileType.AUDIO;
        } else if (filename.endsWith(".mp4") || filename.endsWith(".avi") || filename.endsWith(".mov")) {
            return FileType.VIDEO;
        }
        
        return FileType.UNKNOWN;
    }
    
    protected boolean isResumeContent(String content) {
        String lowerContent = content.toLowerCase();
        return lowerContent.contains("resume") || 
               lowerContent.contains("experience") || 
               lowerContent.contains("education") ||
               lowerContent.contains("skills") ||
               (lowerContent.contains("@") && lowerContent.contains("email"));
    }
    
    private int countWords(String content) {
        if (StringUtils.isEmpty(content)) {
            return 0;
        }
        // Handle multiple spaces and newlines better
        String[] words = content.trim().split("\\s+");
        int count = 0;
        for (String word : words) {
            if (!word.isEmpty()) {
                count++;
            }
        }
        return count;
    }
    
    private String getImageFormat(MultipartFile file) {
        String filename = file.getOriginalFilename().toLowerCase();
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) return "JPEG";
        if (filename.endsWith(".png")) return "PNG";
        if (filename.endsWith(".gif")) return "GIF";
        if (filename.endsWith(".bmp")) return "BMP";
        return "UNKNOWN";
    }
    
    private String getAudioFormat(MultipartFile file) {
        String filename = file.getOriginalFilename().toLowerCase();
        if (filename.endsWith(".mp3")) return "MP3";
        if (filename.endsWith(".wav")) return "WAV";
        if (filename.endsWith(".m4a")) return "M4A";
        if (filename.endsWith(".flac")) return "FLAC";
        return "UNKNOWN";
    }
    
    private String getVideoFormat(MultipartFile file) {
        String filename = file.getOriginalFilename().toLowerCase();
        if (filename.endsWith(".mp4")) return "MP4";
        if (filename.endsWith(".avi")) return "AVI";
        if (filename.endsWith(".mov")) return "MOV";
        if (filename.endsWith(".mkv")) return "MKV";
        return "UNKNOWN";
    }
    
    protected FileProcessingResult createErrorResult(String filename, String error) {
        FileProcessingResult result = new FileProcessingResult();
        result.setSuccess(false);
        result.setError(error);
        result.setFileName(filename);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
    
    /**
     * Shutdown the executor service
     */
    public void shutdown() {
        executorService.shutdown();
    }
    
    // Enum and supporting classes
    public enum FileType {
        TEXT, IMAGE, PDF, AUDIO, VIDEO, UNKNOWN
    }
    
    public static class ProcessingOptions {
        private boolean extractResume = false;
        private boolean performOcr = false;
        private boolean transcribe = false;
        private boolean analyze = false;
        
        // Getters and setters
        public boolean isExtractResume() { return extractResume; }
        public void setExtractResume(boolean extractResume) { this.extractResume = extractResume; }
        public boolean isPerformOcr() { return performOcr; }
        public void setPerformOcr(boolean performOcr) { this.performOcr = performOcr; }
        public boolean isTranscribe() { return transcribe; }
        public void setTranscribe(boolean transcribe) { this.transcribe = transcribe; }
        public boolean isAnalyze() { return analyze; }
        public void setAnalyze(boolean analyze) { this.analyze = analyze; }
    }
    
    public static class FileProcessingResult {
        private boolean success;
        private String message;
        private String error;
        private FileType fileType;
        private String fileName;
        private long fileSize;
        private long timestamp;
        private int index;
        private int totalFiles;
        
        // Content-specific fields
        private Resume resumeData;
        private int wordCount;
        private int characterCount;
        private String imageFormat;
        private String audioFormat;
        private String videoFormat;
        
        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public FileType getFileType() { return fileType; }
        public void setFileType(FileType fileType) { this.fileType = fileType; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public long getFileSize() { return fileSize; }
        public void setFileSize(long fileSize) { this.fileSize = fileSize; }
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
        public int getIndex() { return index; }
        public void setIndex(int index) { this.index = index; }
        public int getTotalFiles() { return totalFiles; }
        public void setTotalFiles(int totalFiles) { this.totalFiles = totalFiles; }
        public Resume getResumeData() { return resumeData; }
        public void setResumeData(Resume resumeData) { this.resumeData = resumeData; }
        public int getWordCount() { return wordCount; }
        public void setWordCount(int wordCount) { this.wordCount = wordCount; }
        public int getCharacterCount() { return characterCount; }
        public void setCharacterCount(int characterCount) { this.characterCount = characterCount; }
        public String getImageFormat() { return imageFormat; }
        public void setImageFormat(String imageFormat) { this.imageFormat = imageFormat; }
        public String getAudioFormat() { return audioFormat; }
        public void setAudioFormat(String audioFormat) { this.audioFormat = audioFormat; }
        public String getVideoFormat() { return videoFormat; }
        public void setVideoFormat(String videoFormat) { this.videoFormat = videoFormat; }
    }
}