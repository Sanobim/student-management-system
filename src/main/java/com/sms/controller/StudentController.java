package com.sms.controller;

import com.sms.model.Student;
import com.sms.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllStudents() {
        List<Student> students = studentService.getAllStudents();
        List<Map<String, Object>> response = students.stream().map(this::toMap).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getStudent(@PathVariable Long id) {
        return studentService.getStudentById(id)
                .map(s -> ResponseEntity.ok(toMap(s)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createStudent(@RequestBody Map<String, Object> data) {
        try {
            Student student = studentService.createStudent(data);
            return ResponseEntity.ok(toMap(student));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        try {
            Student student = studentService.updateStudent(id, data);
            return ResponseEntity.ok(toMap(student));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok(Map.of("message", "Student deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    private Map<String, Object> toMap(Student s) {
        return Map.ofEntries(
            Map.entry("id", s.getId()),
            Map.entry("studentId", s.getStudentId()),
            Map.entry("firstName", s.getFirstName()),
            Map.entry("lastName", s.getLastName()),
            Map.entry("fullName", s.getFullName()),
            Map.entry("email", s.getEmail()),
            Map.entry("phone", s.getPhone() != null ? s.getPhone() : ""),
            Map.entry("address", s.getAddress() != null ? s.getAddress() : ""),
            Map.entry("isActive", s.getIsActive()),
            Map.entry("createdAt", s.getCreatedAt() != null ? s.getCreatedAt().toString() : ""),
            Map.entry("enrolledCourses", s.getCourses().size())
        );
    }
}
