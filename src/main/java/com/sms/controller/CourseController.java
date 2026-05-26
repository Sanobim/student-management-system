package com.sms.controller;

import com.sms.model.Course;
import com.sms.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllCourses() {
        List<Course> courses = courseService.getAllCourses();
        List<Map<String, Object>> response = courses.stream().map(this::toMap).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    public ResponseEntity<List<Map<String, Object>>> getActiveCourses() {
        List<Course> courses = courseService.getActiveCourses();
        List<Map<String, Object>> response = courses.stream().map(this::toMap).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCourse(@PathVariable Long id) {
        return courseService.getCourseById(id)
                .map(c -> ResponseEntity.ok(toMap(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createCourse(@RequestBody Map<String, Object> data) {
        try {
            Course course = courseService.createCourse(data);
            return ResponseEntity.ok(toMap(course));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCourse(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        try {
            Course course = courseService.updateCourse(id, data);
            return ResponseEntity.ok(toMap(course));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id) {
        try {
            courseService.deleteCourse(id);
            return ResponseEntity.ok(Map.of("message", "Course deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    private Map<String, Object> toMap(Course c) {
        return Map.ofEntries(
            Map.entry("id", c.getId()),
            Map.entry("courseName", c.getCourseName()),
            Map.entry("courseCode", c.getCourseCode()),
            Map.entry("duration", c.getDuration() != null ? c.getDuration() : ""),
            Map.entry("courseFee", c.getCourseFee() != null ? c.getCourseFee() : 0),
            Map.entry("description", c.getDescription() != null ? c.getDescription() : ""),
            Map.entry("isActive", c.getIsActive()),
            Map.entry("enrolledStudents", c.getStudents().size())
        );
    }
}
