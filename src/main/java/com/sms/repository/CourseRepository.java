package com.sms.repository;

import com.sms.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByCourseCode(String courseCode);
    boolean existsByCourseCode(String courseCode);
    List<Course> findByIsActiveTrue();
    List<Course> findAllByOrderByCreatedAtDesc();

    @Query("SELECT c FROM Course c LEFT JOIN c.students s GROUP BY c ORDER BY COUNT(s) DESC LIMIT 1")
    Optional<Course> findTopPerformingCourse();
}
