# Contributing to BAML Java Demo

Thank you for your interest in contributing to this BAML Java demo project!

## 🎯 **Project Purpose**

This project demonstrates **BAML (BoundaryML) integration with Java applications**. It's designed to be:
- A **learning resource** for developers new to BAML
- A **reference implementation** for Java-BAML integration
- A **demo application** for presentations and workshops
- A **foundation** for building production BAML applications

## 🤝 **How to Contribute**

### 🐛 **Bug Reports**
- Open an issue with detailed description
- Include steps to reproduce
- Add expected vs actual behavior
- Include environment details (Java version, OS, BAML version)

### 💡 **Feature Requests**
- Open an issue with "Enhancement" label
- Describe the use case and benefit
- Consider if it fits the demo purpose
- Provide examples if possible

### 🔧 **Code Contributions**

#### **Before You Start**
1. Fork this repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Ensure you have BAML CLI installed for testing

#### **Development Guidelines**
- **Java 21+** with modern language features
- **Maven** for dependency management
- **Follow existing code style** (similar to existing files)
- **Add unit tests** for new functionality
- **Update documentation** for API changes

#### **Areas for Contribution**

**🎨 UI/UX Improvements**
- Better CLI menus and user interaction
- Enhanced error messages
- Progress indicators for long operations

**🔧 Technical Enhancements**
- Additional BAML function demonstrations
- Performance optimizations
- Caching mechanisms
- Connection pooling for production use

**📊 Monitoring & Observability**
- Metrics collection
- Health check improvements
- Performance monitoring
- Error tracking integration

**🧪 Testing**
- Integration tests with BAML server
- Performance tests
- Load testing for REST API
- Automated end-to-end tests

**📚 Documentation**
- API documentation improvements
- Additional examples and tutorials
- Troubleshooting guides
- Performance tuning documentation

### 📝 **Development Workflow**

1. **Code Changes**
   ```bash
   # Make your changes
   mvn compile
   ```

2. **Test Your Changes**
   ```bash
   # Run unit tests
   mvn test
   
   # Start BAML server for integration testing
   cd ../baml-java-example
   baml dev
   ```

3. **Verify Demo Functionality**
   ```bash
   # Test interactive CLI
   mvn exec:java -Dexec.mainClass="com.example.DemoApp"
   
   # Test REST API
   mvn spring-boot:run -Dspring-boot.run.mainClass="com.example.BamlDemoApiApplication"
   ```

4. **Submit Your Changes**
   ```bash
   git add .
   git commit -m "feat: add amazing feature"
   git push origin feature/amazing-feature
   ```

5. **Create Pull Request**
   - Provide clear description of changes
   - Include screenshots if UI changes
   - Reference any related issues
   - Ensure all tests pass

## 🏗️ **Project Structure**

```
baml-java-app/
├── src/main/java/com/example/    # Main source code
├── src/test/java/com/example/   # Test code
├── src/main/resources/           # Configuration files
├── docs/                       # Additional documentation
├── README.md                   # Main documentation
├── QUICK_START.md             # Quick reference
└── pom.xml                    # Maven configuration
```

## 🎨 **Code Style Guidelines**

### **Java Conventions**
- Use **modern Java 21+ features** (records, pattern matching, etc.)
- Follow **existing naming patterns**
- **Method names**: `camelCase` with descriptive verbs
- **Class names**: `PascalCase` with clear purpose
- **Constants**: `UPPER_SNAKE_CASE`

### **Documentation Conventions**
- **JavaDoc** for public methods and classes
- **Inline comments** for complex logic
- **README updates** for new features
- **CHANGELOG entries** for all changes

### **Testing Conventions**
- **Arrange-Act-Assert** pattern
- **Descriptive test method names**
- **Mock external dependencies** (BAML API)
- **Test both success and error scenarios**

## 🚀 **Getting Started with Development**

### **Prerequisites**
- Java 21+
- Maven 3.8+
- BAML CLI installed
- Git

### **Initial Setup**
```bash
# Clone your fork
git clone https://github.com/your-username/baml-java-app.git
cd baml-java-app

# Install dependencies
mvn clean install

# Start BAML server for testing
cd path/to/baml-project
baml dev
```

### **Verify Setup**
```bash
# Run tests
mvn test

# Try the demo
mvn exec:java -Dexec.mainClass="com.example.DemoApp"
```

## 📋 **Pull Request Template**

Use this template for your PR:

```markdown
## Description
Brief description of changes and motivation.

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Documentation update
- [ ] Performance improvement
- [ ] Code refactoring

## Testing
- [ ] Unit tests pass
- [ ] Integration tests pass (with BAML server)
- [ ] Manual testing completed

## Checklist
- [ ] Code follows project style guidelines
- [ ] Self-review completed
- [ ] Documentation updated
- [ ] CHANGELOG.md updated
- [ ] All tests passing
```

## 🤔 **Questions?**

- Open an issue for discussion
- Check existing documentation
- Review the main README for guidance

## 📄 **License**

By contributing, you agree that your contributions will be licensed under the same license as the project.

---

**Thank you for contributing to the BAML Java demo!** 🎉