package com.sms.config;

import com.sms.model.AdminUser;
import com.sms.model.Course;
import com.sms.model.Student;
import com.sms.repository.AdminUserRepository;
import com.sms.repository.CourseRepository;
import com.sms.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private AdminUserRepository adminUserRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedCourses();
        seedStudents();
    }

    private void seedAdmin() {
        if (adminUserRepository.findByEmail("admin@sms.com").isEmpty()) {
            AdminUser admin = new AdminUser();
            admin.setEmail("admin@sms.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("Admin User");
            admin.setRole("ADMIN");
            adminUserRepository.save(admin);
            System.out.println("✅ Default admin created: admin@sms.com / admin123");
        }
    }

    private void seedCourses() {
        if (courseRepository.count() == 0) {
            courseRepository.save(buildCourse("Introduction to Computer Science", "ICS", "4 Months", new BigDecimal("3999"), "A fundamental course covering algorithms, data structures, and computer architecture."));
            courseRepository.save(buildCourse("Web Development Bootcamp", "WDB", "6 Months", new BigDecimal("7999"), "Full-stack web development covering HTML, CSS, JavaScript, React, and Node.js."));
            courseRepository.save(buildCourse("Data Structures & Algorithms", "DSA", "5 Months", new BigDecimal("5999"), "Deep dive into data structures, algorithms, and problem-solving techniques."));
            courseRepository.save(buildCourse("Cloud Computing", "CC101", "3 Months", new BigDecimal("4999"), "Introduction to cloud platforms, AWS, Azure, and deployment strategies."));
            System.out.println("✅ Sample courses seeded.");
        }
    }

    private void seedStudents() {
        if (studentRepository.count() == 0) {
            studentRepository.save(buildStudent("STU001", "John", "Doe", "john.doe@example.com", "12454564554"));
            studentRepository.save(buildStudent("STU002", "Jane", "Smith", "jane.smith@example.com", "12454564554"));
            studentRepository.save(buildStudent("STU003", "Mike", "Johnson", "mike.j@example.com", "12454564554"));
            System.out.println("✅ Sample students seeded.");
        }
    }

    private Course buildCourse(String name, String code, String duration, BigDecimal fee, String desc) {
        Course c = new Course();
        c.setCourseName(name);
        c.setCourseCode(code);
        c.setDuration(duration);
        c.setCourseFee(fee);
        c.setDescription(desc);
        c.setIsActive(true);
        return c;
    }

    private Student buildStudent(String studentId, String first, String last, String email, String phone) {
        Student s = new Student();
        s.setStudentId(studentId);
        s.setFirstName(first);
        s.setLastName(last);
        s.setEmail(email);
        s.setPhone(phone);
        s.setAddress("123 Main St, Springfield, IL 62704");
        s.setIsActive(true);
        return s;
    }
}
