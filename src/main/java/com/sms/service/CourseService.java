package com.sms.service;

import com.sms.model.Course;
import com.sms.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    public List<Course> getAllCourses() {
        return courseRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Course> getActiveCourses() {
        return courseRepository.findByIsActiveTrue();
    }

    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public Course createCourse(Map<String, Object> data) {
        Course course = new Course();
        course.setCourseName((String) data.get("courseName"));
        course.setCourseCode(((String) data.get("courseCode")).toUpperCase());
        course.setDuration((String) data.get("duration"));
        course.setDescription((String) data.get("description"));
        course.setIsActive(true);

        if (data.get("courseFee") != null) {
            course.setCourseFee(new BigDecimal(data.get("courseFee").toString()));
        }

        if (courseRepository.existsByCourseCode(course.getCourseCode())) {
            throw new RuntimeException("Course code already exists: " + course.getCourseCode());
        }

        return courseRepository.save(course);
    }

    public Course updateCourse(Long id, Map<String, Object> data) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));

        if (data.get("courseName") != null) course.setCourseName((String) data.get("courseName"));
        if (data.get("courseCode") != null) course.setCourseCode(((String) data.get("courseCode")).toUpperCase());
        if (data.get("duration") != null) course.setDuration((String) data.get("duration"));
        if (data.get("description") != null) course.setDescription((String) data.get("description"));
        if (data.get("isActive") != null) course.setIsActive((Boolean) data.get("isActive"));
        if (data.get("courseFee") != null) {
            course.setCourseFee(new BigDecimal(data.get("courseFee").toString()));
        }

        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new RuntimeException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }

    public long countCourses() {
        return courseRepository.count();
    }

    public Optional<Course> getTopPerformingCourse() {
        return courseRepository.findTopPerformingCourse();
    }
}
