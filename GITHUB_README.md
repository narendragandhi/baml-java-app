# BAML Java Demo

A comprehensive Java demo showcasing BAML (BoundaryML) integration through interactive CLI and REST API.

## 🚀 Quick Start

```bash
# 1. Start BAML Server
cd ../baml-java-example
baml dev

# 2. Run Interactive Demo
mvn exec:java -Dexec.mainClass="com.example.DemoApp"

# 3. Start REST API
mvn spring-boot:run -Dspring-boot.run.mainClass="com.example.BamlDemoApiApplication"

# 4. Test API
curl http://localhost:8080/baml-demo/api/v1/baml/health
```

## 📋 Features

- ✅ **Interactive CLI** - Menu-driven demo with all BAML functions
- ✅ **Resume Extraction** - Text and file-based resume parsing  
- ✅ **File Processing** - Multi-format support (text, images, PDF, audio, video)
- ✅ **REST API** - Full Spring Boot API with 6 endpoints
- ✅ **Batch Processing** - Async processing for multiple items
- ✅ **Documentation** - Complete setup guide and examples

## 🏗️ Project Structure

```
baml-java-app/
├── src/main/java/com/example/
│   ├── DemoApp.java              # Interactive CLI
│   ├── ResumeExtractor.java       # Resume extraction service
│   ├── FileProcessingService.java # Multi-format file processing
│   ├── BamlDemoController.java  # REST API controller
│   ├── BamlDemoApiApplication.java # Spring Boot app
│   └── App.java                  # Original simple app
├── src/test/java/com/example/
│   ├── AppTest.java             # Core app tests
│   ├── ResumeExtractorTest.java   # Resume extractor tests
│   ├── FileProcessingServiceTest.java # File processing tests
│   ├── BamlDemoControllerTest.java # REST API tests
│   └── DemoAppSimpleTest.java  # CLI tests
├── README.md                   # Complete setup guide
├── QUICK_START.md              # Quick reference
└── pom.xml                    # Maven configuration
```

## 📖 Documentation

- **[README.md](README.md)** - Complete setup and usage guide
- **[QUICK_START.md](QUICK_START.md)** - Quick start reference

## 🧪 Testing

```bash
# Run core tests
mvn test -Dtest=AppTest,ResumeExtractorTest,DemoAppSimpleTest

# Run all tests (requires BAML server)
mvn test
```

## 📊 REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/baml/health` | Health check |
| GET | `/api/v1/baml/config` | Configuration info |
| POST | `/api/v1/baml/hello` | Say Hello function |
| POST | `/api/v1/baml/resume/extract` | Extract resume from text |
| POST | `/api/v1/baml/resume/extract/file` | Extract resume from file |
| POST | `/api/v1/baml/batch/hello` | Batch processing |

## 🔧 Requirements

- **Java 21+**
- **Maven 3.8+**
- **BAML Dev Server** (port 2024)

## 📝 License

This project demonstrates BAML Java integration capabilities.