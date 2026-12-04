package com.qlktx.repository;

import com.qlktx.entity.StudentViolation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentViolationRepository extends JpaRepository<StudentViolation, Long> {
    List<StudentViolation> findByStudentIdOrderByOccurredAtDesc(Long studentId);
    List<StudentViolation> findAllByOrderByOccurredAtDesc();
    long countByStudentId(Long studentId);
}
