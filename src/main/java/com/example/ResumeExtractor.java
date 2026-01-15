package com.example;

import com.example.bamlclient.ApiClient;
import com.example.bamlclient.ApiException;
import com.example.bamlclient.Configuration;
import com.example.bamlclient.api.DefaultApi;
import com.example.bamlclient.model.ExtractResumeRequest;
import com.example.bamlclient.model.Resume;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

/**
 * Resume Extraction Service for BAML Java Integration
 * 
 * This service provides functionality to extract structured data
 * from resume text using BAML's ExtractResume function.
 */
public class ResumeExtractor {
    
    private final DefaultApi defaultApi;
    
    // Constructor for dependency injection, used for testing
    public ResumeExtractor(DefaultApi defaultApi) {
        this.defaultApi = defaultApi;
    }
    
    // Default constructor for production use
    public ResumeExtractor() {
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        // The BAML dev server usually runs on port 2024 by default.
        // If your BAML server is running on a different address/port, uncomment and set it here.
        // defaultClient.setBasePath("http://localhost:2024");
        this.defaultApi = new DefaultApi(defaultClient);
    }
    
    /**
     * Extract resume data from text string
     * 
     * @param resumeText The resume text to analyze
     * @return Extracted resume information
     * @throws ApiException If the BAML API call fails
     */
    public Resume extractFromText(String resumeText) throws ApiException {
        if (StringUtils.isEmpty(resumeText)) {
            throw new IllegalArgumentException("Resume text cannot be null or empty");
        }
        
        ExtractResumeRequest request = new ExtractResumeRequest();
        request.setResume(resumeText);
        
        return defaultApi.extractResume(request);
    }
    
    /**
     * Extract resume data from a text file
     * 
     * @param filePath Path to the text file containing resume data
     * @return Extracted resume information
     * @throws IOException If the file cannot be read
     * @throws ApiException If the BAML API call fails
     */
    public Resume extractFromFile(String filePath) throws IOException, ApiException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IOException("File not found: " + filePath);
        }
        
        String content = Files.readString(path);
        return extractFromText(content);
    }
    
    /**
     * Extract resume data from multiple files
     * 
     * @param filePaths List of file paths to process
     * @return List of extracted resume information
     */
    public List<Resume> extractFromMultipleFiles(List<String> filePaths) {
        return filePaths.parallelStream()
            .map(filePath -> {
                try {
                    return extractFromFile(filePath);
                } catch (Exception e) {
                    System.err.println("Error processing file " + filePath + ": " + e.getMessage());
                    return null;
                }
            })
            .filter(resume -> resume != null)
            .toList();
    }
    
    /**
     * Print extracted resume information in a formatted way
     * 
     * @param resume The resume object to display
     */
    public void printResumeInfo(Resume resume) {
        System.out.println("\n📋 Extracted Resume Information");
        System.out.println("================================");
        
        if (resume == null) {
            System.out.println("❌ No resume data available");
            return;
        }
        
        printField("Name", resume.getName());
        printField("Email", resume.getEmail());
        // Note: The Resume model only has name, email, experience, and skills fields
        // printField("Phone", resume.getPhone());
        // printField("LinkedIn", resume.getLinkedin());
        // printField("GitHub", resume.getGithub());
        // printField("Summary", resume.getSummary());
        
        if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
            System.out.println("🎯 Skills: " + String.join(", ", resume.getSkills()));
        }
        
        if (resume.getExperience() != null && !resume.getExperience().isEmpty()) {
            System.out.println("💼 Experience:");
            resume.getExperience().forEach(exp -> 
                System.out.println("   • " + exp));
        }
        
        // Note: The Resume model doesn't have education field
        // if (resume.getEducation() != null && !resume.getEducation().isEmpty()) {
        //     System.out.println("🎓 Education:");
        //     resume.getEducation().forEach(edu -> 
        //         System.out.println("   • " + edu));
        // }
        
        System.out.println();
    }
    
    /**
     * Helper method to print a field if it exists
     */
    private void printField(String label, String value) {
        if (StringUtils.isNotEmpty(value)) {
            System.out.println("👤 " + label + ": " + value);
        }
    }
    
    /**
     * Interactive resume extraction demo
     */
    public void runInteractiveDemo() {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("📄 Resume Extraction Interactive Demo");
        System.out.println("=====================================");
        System.out.println();
        
        while (true) {
            System.out.println("Choose extraction method:");
            System.out.println("1. 📝 Enter resume text manually");
            System.out.println("2. 📁 Read from text file");
            System.out.println("3. 🔄 Process multiple files");
            System.out.println("4. 📋 Use sample resume");
            System.out.println("0. 🚪 Back to main menu");
            System.out.print("Enter choice (0-4): ");
            
            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid choice. Please try again.");
                continue;
            }
            
            switch (choice) {
                case 1:
                    extractFromManualInput(scanner);
                    break;
                case 2:
                    extractFromUserFile(scanner);
                    break;
                case 3:
                    extractFromMultipleUserFiles(scanner);
                    break;
                case 4:
                    extractFromSampleResume();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }
    
    /**
     * Extract resume from manual user input
     */
    private void extractFromManualInput(Scanner scanner) {
        System.out.println("\n📝 Enter Resume Text");
        System.out.println("====================");
        System.out.println("Paste the resume text below (press Enter twice when done):");
        
        StringBuilder resumeText = new StringBuilder();
        String line;
        boolean emptyLine = false;
        
        while (true) {
            line = scanner.nextLine();
            if (line.trim().isEmpty()) {
                if (emptyLine) break;
                emptyLine = true;
            } else {
                emptyLine = false;
            }
            resumeText.append(line).append("\n");
        }
        
        try {
            Resume resume = extractFromText(resumeText.toString());
            printResumeInfo(resume);
        } catch (Exception e) {
            System.err.println("❌ Error extracting resume: " + e.getMessage());
        }
    }
    
    /**
     * Extract resume from user-specified file
     */
    private void extractFromUserFile(Scanner scanner) {
        System.out.println("\n📁 Read Resume from File");
        System.out.println("========================");
        System.out.print("Enter file path: ");
        
        String filePath = scanner.nextLine().trim();
        
        try {
            Resume resume = extractFromFile(filePath);
            printResumeInfo(resume);
        } catch (IOException e) {
            System.err.println("❌ File error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Extraction error: " + e.getMessage());
        }
    }
    
    /**
     * Extract resume from multiple files
     */
    private void extractFromMultipleUserFiles(Scanner scanner) {
        System.out.println("\n🔄 Process Multiple Files");
        System.out.println("==========================");
        System.out.print("Enter file paths (comma-separated): ");
        
        String filePathsInput = scanner.nextLine().trim();
        List<String> filePaths = List.of(filePathsInput.split("\\s*,\\s*"));
        
        System.out.println("🔄 Processing " + filePaths.size() + " files...");
        
        List<Resume> resumes = extractFromMultipleFiles(filePaths);
        
        System.out.println("✅ Processing completed!");
        System.out.println("📊 Results: " + resumes.size() + " resumes extracted successfully");
        
        for (int i = 0; i < resumes.size(); i++) {
            System.out.println("\n--- Resume " + (i + 1) + " ---");
            printResumeInfo(resumes.get(i));
        }
    }
    
    /**
     * Extract resume from sample data
     */
    private void extractFromSampleResume() {
        System.out.println("\n📋 Using Sample Resume");
        System.out.println("======================");
        
        String sampleResume = """
            Jane Smith
            Senior Product Manager
            Email: jane.smith@example.com | Phone: (555) 987-6543 | LinkedIn: linkedin.com/in/janesmith
            
            PROFESSIONAL SUMMARY
            Results-driven Product Manager with 8+ years of experience in SaaS products.
            Expertise in agile methodologies, user research, and cross-functional team leadership.
            Proven track record of launching successful products that drive revenue growth.
            
            PROFESSIONAL EXPERIENCE
            Senior Product Manager | CloudTech Inc. | 2020-Present
            - Led product strategy for enterprise SaaS platform serving 10,000+ users
            - Managed product roadmap and prioritized features based on user feedback
            - Collaborated with engineering teams to deliver features on time
            - Increased user engagement by 35% through strategic product improvements
            - Conducted user research and A/B testing to optimize user experience
            
            Product Manager | StartupHub | 2018-2020
            - Developed and launched B2B SaaS product from concept to market
            - Managed product lifecycle including planning, development, and launch
            - Worked closely with sales and marketing to drive product adoption
            - Achieved 200% user growth in first year after launch
            
            Associate Product Manager | TechCorp | 2016-2018
            - Supported product development for mobile applications
            - Conducted market research and competitive analysis
            - Assisted in product requirements documentation
            - Coordinated with design and engineering teams
            
            EDUCATION
            MBA, Concentration in Technology Management
            University of Business | 2016-2018
            GPA: 3.9/4.0
            
            Bachelor of Science in Computer Science
            State University | 2012-2016
            GPA: 3.7/4.0
            
            TECHNICAL SKILLS
            Product Management: JIRA, Confluence, Figma, Mixpanel, Google Analytics
            Technical: SQL, HTML/CSS, JavaScript, REST APIs
            Methodologies: Agile, Scrum, Kanban, Lean Startup
            Tools: Slack, Asana, Trello, Miro, Notion
            
            CERTIFICATIONS
            - Certified Scrum Product Owner (CSPO)
            - Google Analytics Individual Qualification
            - AWS Certified Cloud Practitioner
            """;
        
        try {
            System.out.println("🔄 Extracting data from sample resume...");
            Resume resume = extractFromText(sampleResume);
            printResumeInfo(resume);
        } catch (Exception e) {
            System.err.println("❌ Error extracting sample resume: " + e.getMessage());
        }
    }
}