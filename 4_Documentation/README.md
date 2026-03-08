# Smart Attendance Management System

A comprehensive Java-based attendance management system using QR codes for marking attendance.

## Project Overview

This system allows teachers to start class sessions and generate QR codes that students can scan to mark their attendance. The system includes:

- **Part 1**: Core OOP Design with classes, inheritance, polymorphism, and collections
- **Part 2**: MySQL database integration with full CRUD operations
- **Part 3**: RESTful API endpoints for web service functionality

## Features

### Core Functionality
- Teacher can start class sessions and generate QR codes
- QR codes contain session information with expiration time (default: 60 seconds)
- Students scan QR codes to mark attendance
- Comprehensive validation:
  - Token exists and is not expired
  - Student is enrolled in the course
  - Student hasn't already marked attendance
  - Session is active

### Technical Requirements Met

✅ **Class Design**: 7+ well-structured classes with constructors
- Person (abstract base class)
- Teacher, Student (inherit from Person)
- Course, ClassSession, AttendanceRecord, QRToken

✅ **Inheritance & Polymorphism**: Person → Teacher/Student hierarchy

✅ **Abstract Class/Interface**: 
- Person (abstract class)
- IValidatable (interface)
- Repository<T, ID> (generic interface)

✅ **Class Relationships**:
- **Inheritance**: Teacher, Student extend Person
- **Aggregation**: Course contains Teacher and Students
- **Composition**: ClassSession contains Course
- **Association**: AttendanceRecord associates Student and ClassSession

✅ **SOLID Principles**:
- **SRP**: Each service class has single responsibility
- **OCP**: Repository interface allows extension
- **ISP**: IValidatable interface is focused

✅ **Collections**: ArrayList, HashMap used throughout

✅ **JUnit Testing**: Comprehensive test coverage

✅ **Javadoc**: Full documentation for all public classes and methods

## Project Structure

```
src/
├── main/
│   └── java/
│       └── com/
│           └── attendance/
│               ├── model/          # Domain models
│               ├── service/         # Business logic
│               ├── repository/      # Data access
│               └── AttendanceManagementSystem.java
└── test/
    └── java/
        └── com/
            └── attendance/
                ├── model/          # Model tests
                └── service/         # Service tests
```

## Building and Running

### Prerequisites
- Java 11 or higher
- Maven 3.6 or higher
- MySQL 8.0+ (for Part 2)

### Database Setup (Part 2)

1. **Create Database and Tables**
   ```bash
   mysql -u root -p < database/schema.sql
   ```

2. **Load Sample Data**
   ```bash
   mysql -u root -p < database/sample_data.sql
   ```

3. **Configure Database Connection**
   
   Edit `src/main/java/com/attendance/database/DatabaseConnection.java`:
   - Update `DB_URL` if using different host/port
   - Update `DB_USERNAME` and `DB_PASSWORD` with your MySQL credentials

### Build
```bash
mvn clean compile
```

### Run Tests
```bash
mvn test
```

### Generate Javadoc
```bash
mvn javadoc:javadoc
```

### Run Console Application
```bash
mvn exec:java -Dexec.mainClass="com.attendance.AttendanceManagementSystem"
```

### Run REST API Server
```bash
mvn exec:java -Dexec.mainClass="com.attendance.api.RESTServer"
```

The REST API will be available at `http://localhost:8080`

## Usage Example

### 1. Teacher Starts Class Session
```
1. Select "Teacher: Start Class Session"
2. Enter Course ID (e.g., CS101)
3. System generates QR code with token
```

### 2. Student Marks Attendance
```
1. Student scans QR code
2. QR code contains: session_id, token, expires_at
3. Student app sends: student_id, session_id, token
4. System validates and marks attendance
```

## Database Schema (Part 2)

The system uses MySQL with the following tables:
- `teachers` - Teacher information
- `students` - Student information
- `courses` - Course information
- `class_sessions` - Class session records
- `attendance_records` - Attendance records
- `qr_tokens` - QR token information

## REST API Endpoints (Part 3)

- `GET /sessions` - Get all class sessions
- `POST /sessions` - Start a new class session
- `GET /attendance/{sessionId}` - Get attendance for a session
- `POST /attendance` - Mark attendance
- `PUT /attendance/{recordId}` - Update attendance record
- `DELETE /attendance/{recordId}` - Delete attendance record

## Author

Attendance Management System
Version 1.0

