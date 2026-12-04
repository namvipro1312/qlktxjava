package com.qlktx.repository;

import com.qlktx.entity.RoomRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoomRegistrationRepository extends JpaRepository<RoomRegistration, Long> {
    Optional<RoomRegistration> findByRegistrationCode(String registrationCode);
    List<RoomRegistration> findByStudentIdOrderBySubmittedAtDesc(Long studentId);
    List<RoomRegistration> findAllByOrderBySubmittedAtDesc();
    long countByStatus(String status);
    long countByStudentIdAndStatus(Long studentId, String status);
    boolean existsByStudentIdAndStatus(Long studentId, String status);
}
