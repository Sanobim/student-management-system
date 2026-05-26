package com.sms.service;

import com.sms.model.Course;
import com.sms.model.Student;
import com.sms.repository.CourseRepository;
import com.sms.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class EnrollmentService {

    @Autowired private StudentRepository studentRepository;
    @Autowired private CourseRepository courseRepository;

    public Student enrollStudentToCourses(Long studentId, List<Long> courseIds) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));

        // Replace enrollments with the new set
        Set<Course> newCourses = new java.util.HashSet<>();
        for (Long courseId : courseIds) {
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
            newCourses.add(course);
        }

        student.setCourses(newCourses);
        return studentRepository.save(student);
    }

    public Student getStudentWithCourses(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));
    }

    public long countEnrollmentsThisMonth() {
        // Count students who enrolled any course this month
        return studentRepository.findAll().stream()
                .filter(s -> s.getCreatedAt() != null &&
                        s.getCreatedAt().getMonth() == java.time.LocalDateTime.now().getMonth() &&
                        s.getCreatedAt().getYear() == java.time.LocalDateTime.now().getYear())
                .count();
    }
}
