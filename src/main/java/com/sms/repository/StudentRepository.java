package com.sms.repository;

import com.sms.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByStudentId(String studentId);
    Optional<Student> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByStudentId(String studentId);

    List<Student> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(s) FROM Student s WHERE s.isActive = true")
    long countActiveStudents();

    @Query("SELECT s FROM Student s ORDER BY s.createdAt DESC LIMIT 10")
    List<Student> findRecentStudents();
}
