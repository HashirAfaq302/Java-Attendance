-- Sample Data for Attendance Management System
USE attendance_db;

-- Insert sample teachers
INSERT INTO teachers (teacher_id, name, email, department) VALUES
('T001', 'Dr. John Smith', 'john.smith@university.edu', 'Computer Science'),
('T002', 'Prof. Sarah Johnson', 'sarah.johnson@university.edu', 'Mathematics'),
('T003', 'Dr. Michael Brown', 'michael.brown@university.edu', 'Physics');

-- Insert sample students
INSERT INTO students (student_id, name, email, enrollment_number) VALUES
('S001', 'Alice Johnson', 'alice@student.edu', 'ENR001'),
('S002', 'Bob Williams', 'bob@student.edu', 'ENR002'),
('S003', 'Charlie Brown', 'charlie@student.edu', 'ENR003'),
('S004', 'Diana Davis', 'diana@student.edu', 'ENR004'),
('S005', 'Eve Miller', 'eve@student.edu', 'ENR005');

-- Insert sample courses
INSERT INTO courses (course_id, course_name, course_code, teacher_id) VALUES
('CS101', 'Introduction to Programming', 'CS101', 'T001'),
('CS201', 'Data Structures and Algorithms', 'CS201', 'T001'),
('MATH101', 'Calculus I', 'MATH101', 'T002'),
('PHYS101', 'Physics Fundamentals', 'PHYS101', 'T003');

-- Enroll students in courses
INSERT INTO course_enrollments (student_id, course_id) VALUES
-- CS101 enrollments
('S001', 'CS101'),
('S002', 'CS101'),
('S003', 'CS101'),
('S004', 'CS101'),
-- CS201 enrollments
('S001', 'CS201'),
('S002', 'CS201'),
('S003', 'CS201'),
-- MATH101 enrollments
('S001', 'MATH101'),
('S002', 'MATH101'),
('S005', 'MATH101'),
-- PHYS101 enrollments
('S003', 'PHYS101'),
('S004', 'PHYS101'),
('S005', 'PHYS101');

-- Insert sample class sessions
INSERT INTO class_sessions (session_id, course_id, start_time, end_time, status) VALUES
('CS101-2025-03-01-1', 'CS101', '2025-03-01 10:00:00', '2025-03-01 11:00:00', 'COMPLETED'),
('CS101-2025-03-02-1', 'CS101', '2025-03-02 10:00:00', '2025-03-02 11:00:00', 'ACTIVE'),
('CS201-2025-03-01-1', 'CS201', '2025-03-01 14:00:00', '2025-03-01 15:00:00', 'COMPLETED');

