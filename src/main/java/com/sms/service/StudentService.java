package com.sms.service;

import com.sms.model.Student;
import com.sms.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    public List<Student> getAllStudents() {
        return studentRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Optional<Student> getStudentByStudentId(String studentId) {
        return studentRepository.findByStudentId(studentId);
    }

    public Student createStudent(Map<String, Object> data) {
        Student student = new Student();
        student.setFirstName((String) data.get("firstName"));
        student.setLastName((String) data.get("lastName"));
        student.setEmail((String) data.get("email"));
        student.setPhone((String) data.get("phone"));
        student.setAddress((String) data.get("address"));
        student.setIsActive(true);
        student.setStudentId(generateStudentId());

        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new RuntimeException("Email already in use: " + student.getEmail());
        }

        return studentRepository.save(student);
    }

    public Student updateStudent(Long id, Map<String, Object> data) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + id));

        if (data.get("firstName") != null) student.setFirstName((String) data.get("firstName"));
        if (data.get("lastName") != null) student.setLastName((String) data.get("lastName"));
        if (data.get("email") != null) student.setEmail((String) data.get("email"));
        if (data.get("phone") != null) student.setPhone((String) data.get("phone"));
        if (data.get("address") != null) student.setAddress((String) data.get("address"));
        if (data.get("isActive") != null) student.setIsActive((Boolean) data.get("isActive"));

        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new RuntimeException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    public long countStudents() {
        return studentRepository.count();
    }

    public List<Student> getRecentStudents() {
        return studentRepository.findRecentStudents();
    }

    private String generateStudentId() {
        long count = studentRepository.count() + 1;
        String id = "STU" + String.format("%03d", count);
        while (studentRepository.existsByStudentId(id)) {
            count++;
            id = "STU" + String.format("%03d", count);
        }
        return id;
    }
}
