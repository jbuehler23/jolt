# How to Package for Deployment

This guide shows you how to package your Java application for production deployment.

## Quick Start

Package your application as an executable JAR:

```bash
jolt package
```

This creates `target/<project-name>-<version>-jar-with-dependencies.jar` containing your application and all dependencies.

Run the packaged JAR:

```bash
java -jar target/my-app-0.1.0-jar-with-dependencies.jar
```

## Packaging Formats

Jolt supports two JAR formats:

### 1. Uber-JAR (Fat JAR)

**Default format** - Single JAR containing everything:

```bash
jolt package
```

**Produces:** `target/my-app-0.1.0-jar-with-dependencies.jar`

**Advantages:**
- Single file deployment
- No dependency management needed
- Easy to distribute
- Works everywhere Java is installed

**Disadvantages:**
- Large file size
- Duplicate dependencies across projects
- Slower startup (must unpack everything)

**Best for:**
- Simple applications
- AWS Lambda / Cloud Functions
- Standalone tools
- Distribution to end users

### 2. Slim JAR (Library JAR)

JAR with only your code (no dependencies):

```bash
jolt package --no-uber
```

**Produces:** `target/my-app-0.1.0.jar`

**Advantages:**
- Small file size
- Share dependencies across projects
- Faster builds
- Better for Maven repositories

**Disadvantages:**
- Must manage classpath
- Need to distribute dependencies separately

**Best for:**
- Libraries published to Maven Central
- Modular applications
- Development builds

## Configuration

### Main Class

Specify the main class in `Jolt.toml`:

```toml
[package]
name = "my-app"
version = "0.1.0"
main-class = "com.example.Main"
```

Or specify on command line:

```bash
jolt package --main-class com.example.Main
```

### Custom Output Directory

Change the output directory in `Jolt.toml`:

```toml
[build]
output-dir = "build"
```

Now packages are created in `build/` instead of `target/`.

## Deployment Scenarios

### 1. Standalone Server

Deploy as a background service:

```bash
# Copy JAR to server
scp target/my-app-0.1.0-jar-with-dependencies.jar user@server:/opt/myapp/

# SSH to server
ssh user@server

# Run as background service
nohup java -jar /opt/myapp/my-app-0.1.0-jar-with-dependencies.jar &
```

#### Systemd Service

Create `/etc/systemd/system/myapp.service`:

```ini
[Unit]
Description=My Application
After=network.target

[Service]
Type=simple
User=myapp
WorkingDirectory=/opt/myapp
ExecStart=/usr/bin/java -jar /opt/myapp/my-app-0.1.0-jar-with-dependencies.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

Enable and start:

```bash
sudo systemctl enable myapp
sudo systemctl start myapp
sudo systemctl status myapp
```

### 2. Docker Container

Create a `Dockerfile`:

```dockerfile
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the JAR
COPY target/my-app-0.1.0-jar-with-dependencies.jar app.jar

# Expose port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
docker build -t my-app:0.1.0 .
docker run -p 8080:8080 my-app:0.1.0
```

#### Multi-Stage Build

For smaller images, build inside Docker:

```dockerfile
# Build stage
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

# Copy source
COPY . .

# Build with Jolt
RUN wget -O jolt.jar https://github.com/jolt-build/jolt/releases/download/v0.2.0/jolt-0.2.0-jar-with-dependencies.jar
RUN java -jar jolt.jar package

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
COPY --from=builder /build/target/my-app-0.1.0-jar-with-dependencies.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 3. Kubernetes

Create a Kubernetes deployment:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: my-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: my-app
  template:
    metadata:
      labels:
        app: my-app
    spec:
      containers:
      - name: my-app
        image: my-app:0.1.0
        ports:
        - containerPort: 8080
        env:
        - name: JAVA_OPTS
          value: "-Xmx512m -Xms256m"
        resources:
          requests:
            memory: "256Mi"
            cpu: "250m"
          limits:
            memory: "512Mi"
            cpu: "500m"
---
apiVersion: v1
kind: Service
metadata:
  name: my-app
spec:
  selector:
    app: my-app
  ports:
  - port: 80
    targetPort: 8080
  type: LoadBalancer
```

Deploy:

```bash
kubectl apply -f deployment.yaml
```

### 4. AWS Lambda

Package for AWS Lambda:

```bash
jolt package
```

Create a Lambda handler:

```java
package com.example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

public class LambdaHandler implements RequestHandler<Map<String, Object>, String> {
    @Override
    public String handleRequest(Map<String, Object> event, Context context) {
        return "Hello from Lambda!";
    }
}
```

Add AWS SDK dependency to `Jolt.toml`:

```toml
[dependencies]
"com.amazonaws:aws-lambda-java-core" = "1.2.3"
"com.amazonaws:aws-lambda-java-events" = "3.11.3"
```

Upload to Lambda:

```bash
aws lambda create-function \
  --function-name my-function \
  --runtime java21 \
  --handler com.example.LambdaHandler::handleRequest \
  --zip-file fileb://target/my-app-0.1.0-jar-with-dependencies.jar \
  --role arn:aws:iam::ACCOUNT:role/lambda-role
```

### 5. Cloud Run (GCP)

Deploy to Google Cloud Run:

```bash
# Build container
gcloud builds submit --tag gcr.io/PROJECT_ID/my-app

# Deploy
gcloud run deploy my-app \
  --image gcr.io/PROJECT_ID/my-app \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated
```

### 6. Azure App Service

Deploy to Azure:

```bash
# Create web app
az webapp create \
  --resource-group myResourceGroup \
  --plan myAppServicePlan \
  --name my-app \
  --runtime "JAVA:21"

# Deploy JAR
az webapp deploy \
  --resource-group myResourceGroup \
  --name my-app \
  --src-path target/my-app-0.1.0-jar-with-dependencies.jar \
  --type jar
```

## JVM Tuning

### Memory Settings

Control heap size:

```bash
java -Xmx512m -Xms256m -jar my-app.jar
```

- `-Xmx` - Maximum heap size
- `-Xms` - Initial heap size

### Garbage Collection

Use different GC algorithms:

```bash
# G1 GC (default in Java 11+)
java -XX:+UseG1GC -jar my-app.jar

# ZGC (low latency)
java -XX:+UseZGC -jar my-app.jar

# Shenandoah (low pause times)
java -XX:+UseShenandoahGC -jar my-app.jar
```

### Performance Tuning

Enable performance optimizations:

```bash
java \
  -server \
  -XX:+UseCompressedOops \
  -XX:+TieredCompilation \
  -XX:TieredStopAtLevel=1 \
  -jar my-app.jar
```

### Container-Aware Settings

For containerized deployments:

```bash
java \
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:InitialRAMPercentage=50.0 \
  -jar my-app.jar
```

## Environment-Specific Configuration

### Configuration Files

Use different configs for each environment:

```
src/main/resources/
├── application.properties          # Base config
├── application-dev.properties      # Development
├── application-staging.properties  # Staging
└── application-prod.properties     # Production
```

Select profile at runtime:

```bash
java -Dspring.profiles.active=prod -jar my-app.jar
```

### Environment Variables

Override config with environment variables:

```bash
export DB_HOST=prod-db.example.com
export DB_PORT=5432
export DB_NAME=myapp_prod

java -jar my-app.jar
```

Access in Java:

```java
String dbHost = System.getenv("DB_HOST");
```

### External Configuration

Load config from external file:

```bash
java -Dconfig.file=/etc/myapp/config.properties -jar my-app.jar
```

## Security Considerations

### 1. Don't Bundle Secrets

Never package secrets in the JAR:

```toml
# ❌ BAD - Don't do this
[package]
db-password = "secret123"

# ✅ GOOD - Use environment variables
# Set at runtime: DB_PASSWORD=secret123
```

### 2. Use Secret Management

Use proper secret management:

```bash
# AWS Secrets Manager
aws secretsmanager get-secret-value --secret-id myapp/db-password

# HashiCorp Vault
vault kv get secret/myapp/db-password

# Kubernetes Secrets
kubectl create secret generic myapp-secrets --from-literal=db-password=secret123
```

### 3. Sign Your JARs

Sign JARs for verification:

```bash
jarsigner -keystore mykey.jks \
  -signedjar signed-app.jar \
  my-app.jar \
  myalias
```

### 4. Minimize Attack Surface

Only include necessary dependencies:

```bash
# Review dependencies
jolt deps

# Remove unused dependencies from Jolt.toml
```

## Monitoring and Logging

### Health Checks

Implement health check endpoints:

```java
@RestController
public class HealthController {
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
```

### Logging Configuration

Configure logging for production:

```properties
# application.properties
logging.level.root=INFO
logging.level.com.example=DEBUG
logging.file.name=/var/log/myapp/application.log
logging.file.max-size=10MB
logging.file.max-history=10
```

### Metrics

Expose metrics with Micrometer:

```toml
[dependencies]
"io.micrometer:micrometer-registry-prometheus" = "1.12.0"
```

Access metrics:

```bash
curl http://localhost:8080/actuator/metrics
```

## Performance Optimization

### Ahead-of-Time (AOT) Compilation

For faster startup, consider native images:

```bash
jolt native-build
```

See [Creating Native Images](create-native-image.md) for details.

### Class Data Sharing (CDS)

Reduce startup time with CDS:

```bash
# Create CDS archive
java -Xshare:dump -jar my-app.jar

# Run with CDS
java -Xshare:on -jar my-app.jar
```

### Optimize JAR Size

Minimize dependencies:

```bash
# Analyze JAR contents
jar tvf target/my-app-0.1.0-jar-with-dependencies.jar | less

# Remove unused dependencies from Jolt.toml
```

## Deployment Checklist

Before deploying to production:

- [ ] All tests passing (`jolt test`)
- [ ] Security audit completed
- [ ] Dependencies up to date
- [ ] Configuration externalized (no secrets in JAR)
- [ ] Health checks implemented
- [ ] Logging configured
- [ ] Monitoring set up
- [ ] Resource limits defined
- [ ] Backup strategy in place
- [ ] Rollback plan documented

## What's Next?

- **[Creating Native Images](create-native-image.md)** - Compile to native executables
- **[Managing Dependencies](manage-dependencies.md)** - Optimize dependencies
- **[Tutorial: Production Deployment](../tutorials/05-production-deployment.md)** - Complete deployment guide
- **[Troubleshooting](../troubleshooting.md)** - Common deployment issues

## Troubleshooting

### JAR Won't Start

Check the main class:

```bash
jar xf target/my-app-0.1.0-jar-with-dependencies.jar META-INF/MANIFEST.MF
cat META-INF/MANIFEST.MF
```

Verify `Main-Class` is set correctly.

### Out of Memory

Increase heap size:

```bash
java -Xmx1g -jar my-app.jar
```

### Port Already in Use

Change the port:

```bash
java -Dserver.port=8081 -jar my-app.jar
```

### Dependencies Not Found

Ensure you're using the uber-JAR:

```bash
# Should have "-jar-with-dependencies" in name
ls -lh target/my-app-*-jar-with-dependencies.jar
```
