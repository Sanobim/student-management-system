package com.sms.controller;

import com.sms.model.Course;
import com.sms.model.Student;
import com.sms.service.CourseService;
import com.sms.service.EnrollmentService;
import com.sms.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class EnrollmentController {

    @Autowired private EnrollmentService enrollmentService;
    @Autowired private StudentService studentService;
    @Autowired private CourseService courseService;

    @PostMapping("/enroll")
    public ResponseEntity<?> enrollStudent(@RequestBody Map<String, Object> data) {
        try {
            Long studentId = Long.parseLong(data.get("studentId").toString());
            List<Long> courseIds = ((List<?>) data.get("courseIds")).stream()
                    .map(id -> Long.parseLong(id.toString()))
                    .collect(Collectors.toList());
            Student student = enrollmentService.enrollStudentToCourses(studentId, courseIds);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Student enrolled successfully");
            response.put("studentId", student.getStudentId());
            response.put("enrolledCourses", student.getCourses().size());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/students/{id}/courses")
    public ResponseEntity<?> getStudentCourses(@PathVariable Long id) {
        Student student = enrollmentService.getStudentWithCourses(id);
        List<Map<String, Object>> courses = new ArrayList<>();
        for (Course c : student.getCourses()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("courseName", c.getCourseName());
            map.put("courseCode", c.getCourseCode());
            map.put("courseFee", c.getCourseFee() != null ? c.getCourseFee() : 0);
            map.put("duration", c.getDuration() != null ? c.getDuration() : "");
            courses.add(map);
        }
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        long totalStudents = studentService.countStudents();
        long totalCourses = courseService.countCourses();
        long enrolledThisMonth = enrollmentService.countEnrollmentsThisMonth();
        String topCourse = courseService.getTopPerformingCourse()
                .map(Course::getCourseCode)
                .orElse("N/A");

        List<Student> recent = studentService.getRecentStudents();
        List<Map<String, Object>> recentRegs = new ArrayList<>();
        for (Student s : recent) {
            Map<String, Object> reg = new HashMap<>();
            String courseName = s.getCourses().isEmpty() ? "Not Enrolled"
                    : s.getCourses().iterator().next().getCourseName();
            String duration = s.getCourses().isEmpty() ? "-"
                    : s.getCourses().iterator().next().getDuration();
            reg.put("studentId", "#" + s.getStudentId());
            reg.put("name", s.getFullName());
            reg.put("course", courseName);
            reg.put("enrollDate", s.getCreatedAt() != null ? s.getCreatedAt().toLocalDate().toString() : "");
            reg.put("duration", duration != null ? duration : "-");
            recentRegs.add(reg);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalStudents", totalStudents);
        result.put("totalCourses", totalCourses);
        result.put("topPerformingCourse", topCourse);
        result.put("studentsEnrolledThisMonth", enrolledThisMonth);
        result.put("recentRegistrations", recentRegs);
        return ResponseEntity.ok(result);
    }
}
