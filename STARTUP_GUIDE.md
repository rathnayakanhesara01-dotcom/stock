# Pahana Edu Billing System - Startup Guide

## Current Issues and Solutions

### 1. Java Version Issue ❌
**Problem**: Your system has Java 8, but the app requires Java 17.
**Solution**: You need to install Java 17.

### 2. Maven Not Installed ❌
**Problem**: Maven is not available on your system.
**Solution**: I've added Maven wrapper files (mvnw.cmd) to the project.

### 3. Database Configuration ⚠️
**Problem**: App was configured for PostgreSQL which you may not have installed.
**Solution**: I've created a development profile using H2 in-memory database.

## Step 1: Install Java 17

### Windows Installation Options:

#### Option A: Using Chocolatey (Recommended)
1. Install Chocolatey if you don't have it: https://chocolatey.org/install
2. Open PowerShell as Administrator
3. Run: `choco install openjdk17`

#### Option B: Manual Installation
1. Download OpenJDK 17 from: https://adoptium.net/temurin/releases/?version=17
2. Choose Windows x64 installer (.msi)
3. Run the installer and follow the setup wizard
4. The installer should automatically set JAVA_HOME and update PATH

#### Option C: Using Microsoft Build of OpenJDK
1. Download from: https://docs.microsoft.com/en-us/java/openjdk/download#openjdk-17
2. Install the MSI package
3. It will automatically configure environment variables

### Verify Installation:
```cmd
java -version
```
You should see something like: `openjdk version "17.0.x"`

## Step 2: Run the Application

### Option 1: Using Maven Wrapper (Recommended)
```cmd
# Run with development profile (uses H2 database)
./mvnw.cmd spring-boot:run
```

### Option 2: If Maven Wrapper doesn't work
1. Install Maven from: https://maven.apache.org/download.cgi
2. Add Maven to your PATH
3. Run: `mvn spring-boot:run`

### Option 3: Using IDE
1. Import the project into IntelliJ IDEA or Eclipse
2. Make sure the IDE is using Java 17
3. Run the main class: `PahanaEduBillingSystemApplication`

## What I've Set Up

1. **Maven wrapper**: mvnw.cmd for Windows
2. **Development profile**: Uses H2 database instead of PostgreSQL
3. **Modern Java features**: Uses Java 17 with Spring Boot 3.2.0

## Access the Application

Once running, access:
- **Main App**: http://localhost:8080
- **H2 Console**: http://localhost:8080/h2-console (for database debugging)
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: `password`

## Default Login Credentials
- **Username**: admin
- **Password**: admin123

## If You Still Have Issues

1. **Check Java version**: `java -version` (should be 8+)
2. **Check if port 8080 is free**: Close any other applications using port 8080
3. **Try running tests first**: `./mvnw.cmd test`
4. **Check logs**: Look for error messages in the console output

## Upgrading Later

When you install Java 17+:
1. Update `java.version` in pom.xml to 17
2. Change Spring Boot version back to 3.2.0
3. Update imports from javax.* back to jakarta.*
4. Use PostgreSQL for production

## Need Help?

If you encounter specific error messages, please share them and I can help troubleshoot further.