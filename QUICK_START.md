# BAML Java Demo - Quick Start

## 🚀 Quick Demo

### 1. Start BAML Server
```bash
cd ../baml-java-example
baml dev
```

### 2. Run Interactive Demo
```bash
cd baml-java-app
mvn exec:java -Dexec.mainClass="com.example.DemoApp"
```

### 3. Start REST API
```bash
mvn spring-boot:run -Dspring-boot.run.mainClass="com.example.BamlDemoApiApplication"
```

### 4. Test API
```bash
curl http://localhost:8080/baml-demo/api/v1/baml/health
```

## 📋 Demo Features

- ✅ Interactive CLI with menu
- ✅ Resume extraction from text
- ✅ File processing (text, images, PDF, audio, video)
- ✅ Spring Boot REST API
- ✅ Batch processing
- ✅ Error handling & validation

## 🔧 Requirements

- Java 21+
- Maven 3.8+
- BAML Dev Server (port 2024)

## 📖 Full Documentation

See [README.md](README.md) for detailed setup and usage instructions.