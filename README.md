# Student Management System

A fullstack web application for managing students and courses.

## Technologies Used
- Java 21
- Spring Boot 3.2
- Spring Security + JWT
- MySQL
- HTML, CSS, JavaScript
- Maven

## Features
- Secure login with JWT authentication
- Dashboard with statistics
- Full CRUD for Students
- Full CRUD for Courses
- Enroll students to multiple courses
- Auto-generated Student IDs

## How to Run

### Prerequisites
- Java 21
- Maven 3.9+
- MySQL 8.0+

### Steps
1. Clone the repository
   git clone https://github.com/yourusername/student-management-system.git

2. Create MySQL database
   CREATE DATABASE sms_db;

3. Update application.properties
   spring.datasource.password=your_password

4. Run the project
   cd sms
   mvn spring-boot:run

5. Open browser
   http://localhost:8081

## Login Credentials
- Email: admin@sms.com
- Password: admin123