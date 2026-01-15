# BAML Java Demo

A comprehensive Java demo showcasing BAML (BoundaryML) integration through interactive CLI and REST API.

## 🔗 Related Projects

This demo uses the BAML client from **[baml-java-example](https://github.com/narendragandhi/baml-java-example)** - which contains the BAML source files and generated Java client library.

## 🚀 Quick Start

```bash
# 1. Start BAML Server (from the baml-java-example repo)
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

## 📚 Documentation

- **[Complete Setup Guide](README.md)** - Detailed installation and usage
- **[Quick Start Reference](QUICK_START.md)** - Fast-track setup
- **[Change Log](CHANGELOG.md)** - Version history and changes
- **[Contributing Guide](CONTRIBUTING.md)** - Development guidelines

## 🧪 Testing

```bash
# Run core tests
mvn test -Dtest=AppTest,ResumeExtractorTest,DemoAppSimpleTest

# Run all tests (requires BAML server)
mvn test
```

## 📝 License

MIT License - see [LICENSE](LICENSE) file for details.

---

**🎯 Production-ready BAML Java integration demo**