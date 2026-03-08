package com.attendance;

import com.attendance.model.*;
import com.attendance.repository.InMemoryCourseRepository;
import com.attendance.repository.InMemoryStudentRepository;
import com.attendance.service.AttendanceService;
import com.attendance.service.QRService;

import java.time.LocalDateTime;
import java.util.Scanner;

/**
 * Main application class for the Attendance Management System.
 * This class demonstrates the use of all components and provides a console interface.
 * 
 * @author Attendance Management System
 * @version 1.0
 */
public class AttendanceManagementSystem {
    
    private QRService qrService;
    private AttendanceService attendanceService;
    private InMemoryStudentRepository studentRepository;
    private InMemoryCourseRepository courseRepository;
    private Scanner scanner;
    
    /**
     * Constructor for AttendanceManagementSystem.
     */
    public AttendanceManagementSystem() {
        this.qrService = new QRService();
        this.attendanceService = new AttendanceService(qrService);
        this.studentRepository = new InMemoryStudentRepository();
        this.courseRepository = new InMemoryCourseRepository();
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Main method to run the application.
     * 
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        AttendanceManagementSystem system = new AttendanceManagementSystem();
        system.initializeSampleData();
        system.run();
    }
    
    /**
     * Initializes sample data for testing.
     */
    private void initializeSampleData() {
        // Create sample teacher
        Teacher teacher = new Teacher("T001", "Dr. John Smith", "john.smith@university.edu", "Computer Science");
        
        // Create sample course
        Course course = new Course("CS101", "Introduction to Programming", "CS101");
        course.setTeacher(teacher);
        courseRepository.save(course);
        
        // Create sample students
        Student student1 = new Student("S001", "Alice Johnson", "alice@student.edu", "ENR001");
        Student student2 = new Student("S002", "Bob Williams", "bob@student.edu", "ENR002");
        Student student3 = new Student("S003", "Charlie Brown", "charlie@student.edu", "ENR003");
        
        // Enroll students in course
        student1.enrollInCourse(course);
        student2.enrollInCourse(course);
        student3.enrollInCourse(course);
        course.addStudent(student1);
        course.addStudent(student2);
        course.addStudent(student3);
        
        // Save students
        studentRepository.save(student1);
        studentRepository.save(student2);
        studentRepository.save(student3);
        
        System.out.println("Sample data initialized:");
        System.out.println("- Teacher: " + teacher.getName());
        System.out.println("- Course: " + course.getCourseName());
        System.out.println("- Students: " + course.getEnrolledStudents().size());
    }
    
    /**
     * Main application loop.
     */
    private void run() {
        boolean running = true;
        
        while (running) {
            System.out.println("\n=== Attendance Management System ===");
            System.out.println("1. Teacher: Start Class Session");
            System.out.println("2. Student: Mark Attendance");
            System.out.println("3. View Attendance Records");
            System.out.println("4. Exit");
            System.out.print("Select an option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            switch (choice) {
                case 1:
                    startClassSession();
                    break;
                case 2:
                    markAttendance();
                    break;
                case 3:
                    viewAttendanceRecords();
                    break;
                case 4:
                    running = false;
                    System.out.println("Thank you for using Attendance Management System!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
        
        scanner.close();
    }
    
    /**
     * Handles starting a class session and generating QR code.
     */
    private void startClassSession() {
        System.out.println("\n--- Start Class Session ---");
        
        // Get course
        System.out.print("Enter Course ID (e.g., CS101): ");
        String courseId = scanner.nextLine();
        
        var courseOpt = courseRepository.findById(courseId);
        if (courseOpt.isEmpty()) {
            System.out.println("Course not found!");
            return;
        }
        
        Course course = courseOpt.get();
        
        // Create session
        String sessionId = courseId + "-" + LocalDateTime.now().toString().replace(":", "-");
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusHours(1);
        
        ClassSession session = new ClassSession(sessionId, course, startTime, endTime);
        
        // Generate QR token
        QRToken token = qrService.generateToken(session, 60); // 60 seconds expiration
        
        System.out.println("\n✓ Class session started!");
        System.out.println("Session ID: " + sessionId);
        System.out.println("QR Token: " + token.getToken());
        System.out.println("Expires at: " + token.getExpiresAt());
        System.out.println("\nQR Code JSON Data:");
        System.out.println(qrService.getTokenAsJSON(token.getToken()));
    }
    
    /**
     * Handles student attendance marking.
     */
    private void markAttendance() {
        System.out.println("\n--- Mark Attendance ---");
        
        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();
        
        System.out.print("Enter Session ID: ");
        String sessionId = scanner.nextLine();
        
        System.out.print("Enter QR Token: ");
        String token = scanner.nextLine();
        
        var studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isEmpty()) {
            System.out.println("Student not found!");
            return;
        }
        
        Student student = studentOpt.get();
        
        // For demo purposes, create a session (in real app, fetch from repository)
        var courseOpt = courseRepository.findAll().stream().findFirst();
        if (courseOpt.isEmpty()) {
            System.out.println("No course found!");
            return;
        }
        
        Course course = courseOpt.get();
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(30);
        LocalDateTime endTime = startTime.plusHours(1);
        ClassSession session = new ClassSession(sessionId, course, startTime, endTime);
        
        try {
            AttendanceRecord record = attendanceService.markAttendance(student, session, token);
            System.out.println("\n✓ Attendance marked successfully!");
            System.out.println("Record ID: " + record.getRecordId());
            System.out.println("Marked at: " + record.getMarkedAt());
        } catch (IllegalArgumentException e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    /**
     * Displays attendance records.
     */
    private void viewAttendanceRecords() {
        System.out.println("\n--- Attendance Records ---");
        
        var records = attendanceService.getAllAttendanceRecords();
        if (records.isEmpty()) {
            System.out.println("No attendance records found.");
            return;
        }
        
        System.out.println("Total records: " + records.size());
        for (AttendanceRecord record : records) {
            System.out.println(record);
        }
    }
}

