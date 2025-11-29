# Kafka Message Publisher - Desktop Application

A JavaFX desktop application for publishing messages to Apache Kafka topics. Designed to replace CLI-based message publishing with a user-friendly GUI.

## Table of Contents

1. [Concept & Vision](#concept--vision)
2. [Features](#features)
3. [Architecture](#architecture)
4. [Technology Stack](#technology-stack)
5. [Getting Started](#getting-started)
6. [Testing](#testing)
7. [Deployment](#deployment)
8. [Enterprise Deployment Guide](#enterprise-deployment-guide)
9. [Future Enhancements](#future-enhancements)
10. [Troubleshooting](#troubleshooting)

---

## Concept & Vision

### Problem Statement
Publishing messages to Kafka using CLI tools (like `kafka-console-producer`) is:
- Error-prone (typos in commands, JSON formatting issues)
- Time-consuming (retyping commands for similar messages)
- Difficult to manage across multiple environments
- Hard to track what was sent

### Solution
A desktop GUI application that provides:
- Visual message builder with validation
- Multi-environment support (DEV, STAGING, PROD)
- Template system for reusable messages
- Message history for tracking and resending
- SSL/SASL authentication support

### Target Users
- Developers testing Kafka integrations
- QA engineers validating message processing
- DevOps managing Kafka infrastructure
- Support teams troubleshooting production issues

---

## Features

### Core Features (v1.0)
| Feature | Description |
|---------|-------------|
| **Message Builder** | Visual form with topic, key, payload, and headers |
| **JSON Validation** | Real-time validation with error highlighting |
| **JSON Formatting** | One-click prettify for JSON payloads |
| **Environment Management** | Save multiple Kafka cluster configurations |
| **SSL Support** | Configure truststore/keystore for secure connections |
| **Message Templates** | Save and load reusable message configurations |
| **Message History** | Track sent messages with status (sent/failed) |
| **Connection Testing** | Verify connectivity before sending |

### UI Components
```
┌─────────────────────────────────────────────────────────────┐
│ File  Settings  Help                                        │
├─────────────────────────────────────────────────────────────┤
│ Environment: [DEV ▼]  [Test Connection]   Template: [▼]     │
├─────────────────────────────────────────────────────────────┤
│                                    │                        │
│  Topic Name *                      │    Message History     │
│  [________________________]        │    ────────────────    │
│                                    │    Time   Topic Status │
│  Message Key (Optional)            │    12:30  orders SENT  │
│  [________________________]        │    12:28  users  SENT  │
│                                    │    12:25  orders FAIL  │
│  Payload *        [Validate][Format]│                       │
│  ┌──────────────────────────┐      │                        │
│  │ {                        │      │                        │
│  │   "orderId": "123",      │      │                        │
│  │   "amount": 99.99        │      │                        │
│  │ }                        │      │                        │
│  └──────────────────────────┘      │                        │
│                                    │                        │
│  Headers (Optional)  [+Add][-Remove]│                       │
│  ┌──────────────────────────┐      │                        │
│  │ Key          │ Value     │      │                        │
│  │ correlationId│ abc-123   │      │                        │
│  └──────────────────────────┘      │                        │
│                                    │                        │
│  [Save Template] [Clear] [PUBLISH] │    [Clear History]     │
└─────────────────────────────────────────────────────────────┘
```

---

## Architecture

### High-Level Architecture
```
┌─────────────────────────────────────────────────────────────┐
│                    Kafka Publisher App                       │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────┐  ┌─────────────────────────────────┐  │
│  │   JavaFX UI     │  │         Spring Boot             │  │
│  │                 │  │  ┌───────────────────────────┐  │  │
│  │  ┌───────────┐  │  │  │   KafkaPublisherService   │  │  │
│  │  │   FXML    │◄─┼──┼──│                           │  │  │
│  │  │   Views   │  │  │  │  - Producer management    │  │  │
│  │  └───────────┘  │  │  │  - Message sending        │  │  │
│  │       │         │  │  │  - Connection testing     │  │  │
│  │       ▼         │  │  └───────────────────────────┘  │  │
│  │  ┌───────────┐  │  │  ┌───────────────────────────┐  │  │
│  │  │Controller │──┼──┼──│   EnvironmentService      │  │  │
│  │  │           │  │  │  │   TemplateService         │  │  │
│  │  └───────────┘  │  │  │   HistoryService          │  │  │
│  └─────────────────┘  │  └───────────────────────────┘  │  │
│                       │               │                  │  │
│                       │               ▼                  │  │
│                       │  ┌───────────────────────────┐  │  │
│                       │  │    Local JSON Storage     │  │  │
│                       │  │  ~/.kafka-publisher/      │  │  │
│                       │  │    ├── environments.json  │  │  │
│                       │  │    ├── templates.json     │  │  │
│                       │  │    └── history.json       │  │  │
│                       │  └───────────────────────────┘  │  │
└───────────────────────┴─────────────────────────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │  Kafka Cluster  │
                    │  (Any env)      │
                    └─────────────────┘
```

### Package Structure
```
src/main/java/com/kafkapublisher/
├── KafkaPublisherApp.java      # Application entry point
├── config/                      # Spring configuration
├── controller/                  # JavaFX controllers
│   └── MainController.java
├── model/                       # Data models
│   ├── KafkaEnvironment.java
│   ├── KafkaMessage.java
│   ├── MessageTemplate.java
│   └── PublishResult.java
├── service/                     # Business logic
│   ├── KafkaPublisherService.java
│   ├── EnvironmentService.java
│   ├── TemplateService.java
│   └── HistoryService.java
└── util/                        # Utilities
    └── JsonValidator.java

src/main/resources/
├── fxml/                        # UI layouts
│   └── MainView.fxml
├── styles/                      # CSS styles
│   └── application.css
├── environments/                # Default configs
└── application.yml              # Spring config
```

### Design Patterns Used
| Pattern | Usage |
|---------|-------|
| MVC | Separation of UI (FXML), Controller, and Services |
| Singleton | Spring-managed service beans |
| Factory | KafkaProducer creation in KafkaPublisherService |
| Observer | JavaFX property bindings for real-time updates |
| Repository | Service classes managing JSON persistence |

---

## Technology Stack

| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| Language | Java | 17 | Core language |
| UI Framework | JavaFX | 21 | Desktop GUI |
| Backend | Spring Boot | 3.2.x | DI, configuration |
| Kafka Client | Spring Kafka | 3.1.x | Kafka integration |
| JSON Processing | Jackson | 2.16.x | JSON parsing/formatting |
| Build Tool | Gradle | 8.x | Build automation |
| Packaging | jpackage | JDK 17+ | Native installer |

### Why These Choices?

**Java + JavaFX**
- Cross-platform (Mac, Windows, Linux)
- Native look and feel
- Rich UI components
- Strong Kafka library support

**Spring Boot**
- Dependency injection
- Easy configuration management
- Integration with Spring Kafka
- Production-ready features

**Gradle**
- Flexible build system
- Good JavaFX plugin support
- Easy to customize

---

## Getting Started

### Prerequisites
- Java 17 or higher
- Docker & Docker Compose (for local testing)
- Gradle (optional - wrapper included)

### Local Development Setup

1. **Clone and navigate to project**
   ```bash
   cd /path/to/anil_kafkapublisher
   ```

2. **Start local Kafka (Docker)**
   ```bash
   docker-compose up -d
   ```
   This starts:
   - Zookeeper on port 2181
   - Kafka broker on port 9092
   - Kafka UI on port 8080 (optional, for viewing topics)

3. **Build the application**
   ```bash
   ./gradlew build
   ```

4. **Run the application**
   ```bash
   ./gradlew run
   ```

5. **Access Kafka UI (optional)**
   Open http://localhost:8080 to view topics and messages

### Quick Test
1. Start the app
2. Environment should default to "Local (Docker)"
3. Click "Test Connection" - should show success
4. Enter:
   - Topic: `test-topic`
   - Payload: `{"message": "Hello Kafka!"}`
5. Click "Publish Message"
6. Check Kafka UI to see the message

---

## Testing

### Test Categories

#### 1. Unit Tests
Test individual components in isolation.

```bash
./gradlew test
```

**What's tested:**
- `JsonValidator` - JSON validation and formatting
- `KafkaMessage` - Model serialization
- `MessageTemplate` - Template conversion

#### 2. Integration Tests
Test with embedded Kafka.

```bash
./gradlew integrationTest
```

**What's tested:**
- `KafkaPublisherService` - End-to-end publishing
- `EnvironmentService` - Configuration persistence

#### 3. Manual Testing Checklist

| Test Case | Steps | Expected Result |
|-----------|-------|-----------------|
| Publish simple message | Enter topic, payload, click Publish | Success notification |
| Publish with headers | Add headers, publish | Headers visible in Kafka |
| Invalid JSON detection | Enter malformed JSON | Red border on payload field |
| Format JSON | Enter compact JSON, click Format | Pretty-printed JSON |
| Connection test | Select env, click Test Connection | Success/failure message |
| Template save/load | Save message, reload from dropdown | Fields populated |
| History reload | Double-click history entry | Form populated |
| Environment switch | Change env dropdown | Producer reconnects |

### Test Environment Setup

For integration testing without Docker:
```java
@EmbeddedKafka(partitions = 1, topics = {"test-topic"})
class KafkaPublisherServiceTest {
    // Tests run with embedded Kafka
}
```

---

## Deployment

### Build Native Installer

#### macOS (DMG)
```bash
./gradlew bootJar
./gradlew packageApp
```
Output: `build/installer/KafkaPublisher-1.0.0.dmg`

#### Windows (EXE)
```bash
gradlew.bat bootJar
gradlew.bat packageApp
```
Output: `build/installer/KafkaPublisher-1.0.0.exe`

#### Linux (DEB/RPM)
```bash
./gradlew bootJar
./gradlew packageApp
```
Output: `build/installer/KafkaPublisher-1.0.0.deb`

### Distribution Options

1. **JAR file** (requires Java installed)
   ```bash
   java -jar build/libs/kafka-publisher-1.0.0.jar
   ```

2. **Native installer** (standalone)
   - DMG for macOS
   - EXE/MSI for Windows
   - DEB/RPM for Linux

---

## Enterprise Deployment Guide

### Replicating to Your Organization

This section explains how to deploy this application in your enterprise environment.

#### Step 1: Code Transfer

**Option A: Git Repository**
1. Create new repo in your org's Git (GitHub Enterprise, GitLab, Bitbucket)
2. Push this codebase
3. Set up CI/CD pipeline

**Option B: Manual Transfer**
1. Copy the project folder
2. Remove `.git` directory
3. Initialize new repo

#### Step 2: Configuration Updates

**Update `build.gradle`:**
```groovy
group = 'com.yourorg.tools'  // Your org's group ID
version = '1.0.0'

// Update jpackage configuration
tasks.register('packageApp', Exec) {
    // ...
    '--vendor', 'Your Organization Name',
    // ...
}
```

**Update package names (optional):**
- Rename `com.kafkapublisher` → `com.yourorg.kafkapublisher`
- Update all import statements
- Update `application.yml`

#### Step 3: Environment Configuration

Pre-configure enterprise environments:

**Create `src/main/resources/environments/default-environments.json`:**
```json
[
  {
    "name": "DEV",
    "bootstrapServers": "kafka-dev.yourorg.com:9092",
    "sslEnabled": true,
    "securityProtocol": "SSL",
    "truststorePath": "/path/to/truststore.jks"
  },
  {
    "name": "STAGING",
    "bootstrapServers": "kafka-staging.yourorg.com:9092",
    "sslEnabled": true,
    "securityProtocol": "SSL"
  },
  {
    "name": "PROD",
    "bootstrapServers": "kafka-prod.yourorg.com:9092",
    "sslEnabled": true,
    "securityProtocol": "SASL_SSL",
    "saslMechanism": "PLAIN"
  }
]
```

#### Step 4: Security Considerations

**SSL/TLS Setup:**
1. Obtain SSL certificates from your org's PKI
2. Create truststore with CA certificates
3. Configure truststore path in environment settings

**SASL Authentication:**
1. Update `KafkaPublisherService` for your auth mechanism
2. Common mechanisms:
   - SASL_PLAIN (username/password)
   - SASL_SCRAM-SHA-256/512
   - SASL_GSSAPI (Kerberos)

**Credential Management:**
- Consider integrating with enterprise vault (HashiCorp Vault, CyberArk)
- Add SSO integration if required

#### Step 5: Build & Distribution

**CI/CD Pipeline (GitHub Actions example):**
```yaml
name: Build Kafka Publisher

on:
  push:
    tags: ['v*']

jobs:
  build:
    strategy:
      matrix:
        os: [ubuntu-latest, windows-latest, macos-latest]
    runs-on: ${{ matrix.os }}
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      - run: ./gradlew bootJar packageApp
      - uses: actions/upload-artifact@v3
        with:
          name: installer-${{ matrix.os }}
          path: build/installer/*
```

**Internal Distribution:**
- Upload to internal artifact repository (Nexus, Artifactory)
- Add to software catalog
- Create installation documentation

#### Step 6: User Onboarding

**Create user guide with:**
1. Installation instructions
2. Environment setup (SSL certs location)
3. Common use cases
4. Troubleshooting guide

---

## Future Enhancements

### Short-term (v1.1)
| Feature | Description | Priority |
|---------|-------------|----------|
| Batch Publishing | Send multiple messages from file | High |
| Topic Browser | List available topics per environment | High |
| Export/Import | Export templates/history to file | Medium |
| Dark Mode | Alternative theme | Low |

### Medium-term (v1.5)
| Feature | Description | Priority |
|---------|-------------|----------|
| Consumer Mode | View messages from topics | High |
| Schema Registry | Avro/Protobuf support | High |
| Message Scheduling | Send messages at specific times | Medium |
| Keyboard Shortcuts | Power user efficiency | Medium |

### Long-term (v2.0)
| Feature | Description |
|---------|-------------|
| Plugin System | Extend with custom plugins |
| REST API | Remote control via API |
| Team Features | Shared templates, environments |
| Audit Logging | Track all publishing activity |
| Multi-language | i18n support |

### Technical Improvements
- [ ] Add comprehensive unit tests
- [ ] Implement proper error handling
- [ ] Add logging viewer in UI
- [ ] Performance optimization for large payloads
- [ ] Memory management improvements

---

## Troubleshooting

### Common Issues

#### "Connection refused" error
**Cause:** Kafka broker not running
**Solution:**
```bash
docker-compose up -d
docker-compose ps  # Check status
```

#### "SSL handshake failed"
**Cause:** Invalid SSL configuration
**Solution:**
1. Verify truststore path is correct
2. Check truststore password
3. Ensure certificates are valid

#### Application doesn't start (JavaFX error)
**Cause:** JavaFX modules not loaded
**Solution:**
```bash
# Ensure JavaFX is properly configured
./gradlew clean build
./gradlew run
```

#### "Topic does not exist" warning
**Cause:** Auto topic creation disabled
**Solution:**
- Create topic manually, or
- Enable auto-creation in Kafka config

### Logs Location
- **Application logs:** `~/.kafka-publisher/logs/app.log`
- **Configuration:** `~/.kafka-publisher/`

### Getting Help
1. Check logs for detailed error messages
2. Verify Kafka connectivity with CLI tools
3. Check Kafka broker logs
4. Open an issue in the project repository

---

## License

Internal use - Your Organization

---

## Contributing

1. Fork the repository
2. Create feature branch
3. Make changes with tests
4. Submit pull request

---

*Last updated: November 2024*
