# UML Class Diagram Description

## Class Relationships

### Inheritance
```
Person (abstract)
├── Teacher
└── Student
```

### Aggregation
```
Course
├── Teacher (1 teacher)
└── Student (many students)
```

### Composition
```
ClassSession
└── Course (1 course)
```

### Association
```
AttendanceRecord
├── Student (1 student)
└── ClassSession (1 session)

QRToken
└── ClassSession (1 session)
```

### Service Layer
```
QRService
├── Uses: ClassSession, QRToken
└── Stores: Map<String, QRToken>

AttendanceService
├── Uses: Student, ClassSession, AttendanceRecord, QRToken
├── Uses: QRService
└── Stores: Map<String, AttendanceRecord>
```

### Repository Layer
```
Repository<T, ID> (interface)
├── InMemoryStudentRepository implements Repository<Student, String>
└── InMemoryCourseRepository implements Repository<Course, String>
```

## Class Details

### Person (Abstract)
- `-id: String`
- `-name: String`
- `-email: String`
- `+getId(): String`
- `+getName(): String`
- `+getEmail(): String`
- `+getRole(): String` (abstract)

### Teacher extends Person
- `-department: String`
- `-courses: List<Course>`
- `+getDepartment(): String`
- `+addCourse(Course): void`
- `+removeCourse(Course): void`

### Student extends Person
- `-enrollmentNumber: String`
- `-enrolledCourses: List<Course>`
- `+getEnrollmentNumber(): String`
- `+enrollInCourse(Course): void`
- `+isEnrolledInCourse(String): boolean`

### Course
- `-courseId: String`
- `-courseName: String`
- `-courseCode: String`
- `-teacher: Teacher`
- `-enrolledStudents: List<Student>`
- `+setTeacher(Teacher): void`
- `+addStudent(Student): void`
- `+hasStudent(String): boolean`

### ClassSession
- `-sessionId: String`
- `-course: Course`
- `-startTime: LocalDateTime`
- `-endTime: LocalDateTime`
- `-status: SessionStatus`
- `+isActive(): boolean`
- `+completeSession(): void`

### QRToken
- `-token: String`
- `-sessionId: String`
- `-courseId: String`
- `-createdAt: LocalDateTime`
- `-expiresAt: LocalDateTime`
- `-used: boolean`
- `+isValid(): boolean`
- `+isExpired(): boolean`

### AttendanceRecord
- `-recordId: String`
- `-student: Student`
- `-session: ClassSession`
- `-markedAt: LocalDateTime`
- `-status: AttendanceStatus`
- `-token: String`

### QRService
- `-activeTokens: Map<String, QRToken>`
- `+generateToken(ClassSession, int): QRToken`
- `+validateToken(String): QRToken`
- `+markTokenAsUsed(String): boolean`

### AttendanceService
- `-attendanceRecords: Map<String, AttendanceRecord>`
- `-recordsBySession: Map<String, List<AttendanceRecord>>`
- `-recordsByStudent: Map<String, List<AttendanceRecord>>`
- `-qrService: QRService`
- `+markAttendance(Student, ClassSession, String): AttendanceRecord`
- `+hasStudentMarkedAttendance(String, String): boolean`
- `+getAttendanceBySession(String): List<AttendanceRecord>`

