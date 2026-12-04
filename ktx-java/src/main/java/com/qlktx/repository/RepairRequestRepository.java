package com.qlktx.repository;

import com.qlktx.entity.RepairRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {
    List<RepairRequest> findByStudentIdOrderByReportedAtDesc(Long studentId);
    List<RepairRequest> findAllByOrderByReportedAtDesc();
    long countByStatusIn(Collection<String> statuses);
    long countByStudentIdAndStatusIn(Long studentId, Collection<String> statuses);
}
