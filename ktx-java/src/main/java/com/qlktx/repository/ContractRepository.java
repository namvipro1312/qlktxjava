package com.qlktx.repository;

import com.qlktx.entity.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    Optional<Contract> findByContractCode(String contractCode);
    Optional<Contract> findByRegistrationId(Long registrationId);
    List<Contract> findByStatus(String status);
    List<Contract> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<Contract> findByStudentIdAndStatusOrderByStartDateDesc(Long studentId, String status);
    List<Contract> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);
    long countByStudentIdAndStatus(Long studentId, String status);
    boolean existsByStudentIdAndStatus(Long studentId, String status);
    boolean existsByBedId(Long bedId);
}
