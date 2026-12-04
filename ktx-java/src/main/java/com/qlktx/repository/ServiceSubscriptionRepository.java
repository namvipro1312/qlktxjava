package com.qlktx.repository;

import com.qlktx.entity.ServiceSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceSubscriptionRepository extends JpaRepository<ServiceSubscription, Long> {
    List<ServiceSubscription> findByContractId(Long contractId);
    List<ServiceSubscription> findByContractStudentId(Long studentId);
    long countByContractStudentIdAndStatus(Long studentId, String status);
    boolean existsByContractIdAndServiceIdAndStatus(Long contractId, Long serviceId, String status);
}
