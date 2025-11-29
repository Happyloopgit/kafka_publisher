# Kafka Publisher - Quick Start Guide

## Prerequisites

1. **Java 17+** - Check with `java -version`
2. **Docker** - Check with `docker --version`
3. **Docker Compose** - Check with `docker-compose --version`

## Step 1: Start Local Kafka

```bash
# From the project directory
docker-compose up -d

# Wait ~10 seconds for Kafka to initialize
# Verify it's running:
docker-compose ps
```

You should see:
- `kafka-publisher-zookeeper` - Running
- `kafka-publisher-broker` - Running
- `kafka-publisher-ui` - Running

**Kafka UI**: Open http://localhost:8080 to browse topics and messages.

## Step 2: Build the Application

```bash
# Using Gradle wrapper (downloads Gradle automatically)
./gradlew build

# Or on Windows:
gradlew.bat build
```

## Step 3: Run the Application

```bash
./gradlew run

# Or on Windows:
gradlew.bat run
```

The application window should open.

## Step 4: Test Publishing a Message

1. **Environment**: Should default to "Local (Docker)"
2. Click **"Test Connection"** - Should show success
3. Enter:
   - **Topic**: `test-topic`
   - **Payload**: `{"message": "Hello from Kafka Publisher!", "timestamp": "2024-01-01"}`
4. Click **"Publish Message"**
5. Check the **Kafka UI** at http://localhost:8080 to see your message

## Step 5: Verify in Kafka UI

1. Go to http://localhost:8080
2. Click on "Topics"
3. Click on "test-topic"
4. Click on "Messages"
5. You should see your published message!

## Troubleshooting

### "Connection refused" error
```bash
# Check if Kafka is running
docker-compose ps

# View Kafka logs
docker-compose logs kafka
```

### Application won't start
```bash
# Clean and rebuild
./gradlew clean build

# Check Java version (need 17+)
java -version
```

### Stopping Kafka
```bash
docker-compose down

# To remove all data too:
docker-compose down -v
```

## Next Steps

1. **Add more environments**: Settings → Manage Environments
2. **Save templates**: After building a message, click "Save as Template"
3. **Check history**: Right panel shows all sent messages
4. **Add headers**: Click "+ Add" in the Headers section

## Useful Commands

```bash
# Build only
./gradlew build

# Run tests
./gradlew test

# Create distributable JAR
./gradlew bootJar

# Clean build files
./gradlew clean
```

---

For detailed documentation, see [docs/README.md](docs/README.md)
