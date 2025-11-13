# Troubleshooting Guide

## Build Errors Fixed

### Issue: "cannot find symbol" errors for getters/setters

**Root Cause**: Lombok annotation processor was not properly configured in Maven.

**Solution Applied**: 
- Added Maven compiler plugin with Lombok annotation processor configuration in `pom.xml`
- All entity classes and DTOs now have `@Data` annotation which generates getters/setters automatically

### How to Build the Project

#### Option 1: Using Batch Files (Easiest)

1. **Build the project**:
   ```cmd
   build.bat
   ```

2. **Run the application**:
   ```cmd
   run.bat
   ```

#### Option 2: Using Maven Directly

If Maven is in your PATH:
```cmd
mvn clean install
mvn spring-boot:run
```

If Maven is NOT in your PATH, use full path:
```cmd
C:\Users\nimaa\Downloads\apache-maven-3.9.11-bin\apache-maven-3.9.11\bin\mvn clean install
C:\Users\nimaa\Downloads\apache-maven-3.9.11-bin\apache-maven-3.9.11\bin\mvn spring-boot:run
```

#### Option 3: Add Maven to PATH (Recommended)

1. Open System Environment Variables
2. Add to PATH: `C:\Users\nimaa\Downloads\apache-maven-3.9.11-bin\apache-maven-3.9.11\bin`
3. Restart command prompt
4. Run: `mvn clean install`

---

## Common Build Issues

### 1. Lombok Not Working

**Symptoms**:
- "cannot find symbol" errors for `getId()`, `setId()`, etc.
- Methods like `getEmail()`, `setEmail()` not found

**Solution**:
- Ensure `pom.xml` has the Maven compiler plugin with Lombok configuration (already added)
- Clean and rebuild: `mvn clean compile`
- If using IDE, install Lombok plugin:
  - **IntelliJ IDEA**: File → Settings → Plugins → Search "Lombok" → Install
  - **Eclipse**: Download lombok.jar and run it
  - **VS Code**: Install "Lombok Annotations Support" extension

### 2. MySQL Connection Error

**Symptoms**:
- "Access denied for user 'root'@'localhost'"
- "Unknown database 'smart_expense_db'"

**Solution**:
1. Update credentials in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

2. Create database:
   ```sql
   mysql -u root -p
   CREATE DATABASE smart_expense_db;
   SOURCE database/schema.sql;
   SOURCE database/seed_data.sql;
   ```

### 3. Port 8080 Already in Use

**Symptoms**:
- "Port 8080 is already in use"

**Solution**:
Change port in `application.properties`:
```properties
server.port=8081
```

### 4. Java Version Mismatch

**Symptoms**:
- "invalid target release: 17"
- "class file has wrong version"

**Solution**:
- Ensure Java 17 is installed: `java -version`
- Set JAVA_HOME environment variable to Java 17 installation

### 5. Dependency Download Issues

**Symptoms**:
- "Could not resolve dependencies"
- "Failed to read artifact descriptor"

**Solution**:
1. Clear Maven cache:
   ```cmd
   rmdir /s /q %USERPROFILE%\.m2\repository
   ```

2. Rebuild:
   ```cmd
   mvn clean install -U
   ```

3. Check internet connection and proxy settings

---

## Verification Steps

### 1. Verify Build Success

After running `mvn clean install`, you should see:
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
```

### 2. Verify Application Startup

After running `mvn spring-boot:run`, you should see:
```
===========================================
Smart Expense Planner Backend Started!
API Documentation: http://localhost:8080
===========================================
```

### 3. Test API Endpoints

**Send OTP**:
```cmd
curl -X POST http://localhost:8080/api/auth/send-otp ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"demo@smartexpense.com\"}"
```

**Check console for OTP** (printed in development mode)

**Login**:
```cmd
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"demo@smartexpense.com\",\"otp\":\"YOUR_OTP\"}"
```

---

## IDE-Specific Issues

### IntelliJ IDEA

1. **Enable Annotation Processing**:
   - File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors
   - Check "Enable annotation processing"

2. **Install Lombok Plugin**:
   - File → Settings → Plugins → Marketplace
   - Search "Lombok" → Install → Restart IDE

3. **Invalidate Caches**:
   - File → Invalidate Caches / Restart

### Eclipse

1. **Install Lombok**:
   - Download lombok.jar from https://projectlombok.org/download
   - Run: `java -jar lombok.jar`
   - Select Eclipse installation → Install

2. **Clean Project**:
   - Project → Clean → Clean all projects

### VS Code

1. **Install Extensions**:
   - Java Extension Pack
   - Spring Boot Extension Pack
   - Lombok Annotations Support for VS Code

2. **Reload Window**:
   - Ctrl+Shift+P → "Reload Window"

---

## Database Issues

### Reset Database

If you need to start fresh:

```sql
mysql -u root -p
DROP DATABASE IF EXISTS smart_expense_db;
CREATE DATABASE smart_expense_db;
USE smart_expense_db;
SOURCE C:/Users/nimaa/Desktop/smart-expense-backend/database/schema.sql;
SOURCE C:/Users/nimaa/Desktop/smart-expense-backend/database/seed_data.sql;
```

### Check Database Connection

```sql
mysql -u root -p
USE smart_expense_db;
SHOW TABLES;
SELECT * FROM users;
SELECT * FROM categories;
```

---

## Performance Issues

### Slow Startup

**Cause**: First-time dependency download or ML model initialization

**Solution**:
- Wait for first startup (may take 2-3 minutes)
- Subsequent startups will be faster

### High Memory Usage

**Cause**: ML models loaded in memory

**Solution**:
- Increase JVM heap size:
  ```cmd
  set MAVEN_OPTS=-Xmx2048m
  mvn spring-boot:run
  ```

---

## Getting Help

If issues persist:

1. **Check Logs**:
   - Look for error messages in console output
   - Check `logs/` directory if logging is configured

2. **Verify Prerequisites**:
   - Java 17: `java -version`
   - Maven 3.6+: `mvn -version`
   - MySQL 8.0+: `mysql --version`

3. **Clean Build**:
   ```cmd
   mvn clean
   rmdir /s /q target
   mvn install
   ```

4. **Check Documentation**:
   - `README.md` - Setup guide
   - `API_DOCUMENTATION.md` - API reference
   - `QUICKSTART.md` - Quick start guide

---

## Success Checklist

- [ ] Java 17 installed and in PATH
- [ ] Maven 3.6+ installed
- [ ] MySQL 8.0+ running
- [ ] Database created and schema loaded
- [ ] `application.properties` configured with correct credentials
- [ ] Lombok plugin installed in IDE (if using IDE)
- [ ] `mvn clean install` runs successfully
- [ ] Application starts without errors
- [ ] Can send OTP to demo user
- [ ] Can login and receive JWT token

---

**Last Updated**: November 2024  
**Version**: 1.0.0
