package com.qlktx.repository;

import com.qlktx.entity.ServiceUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceUsageRepository extends JpaRepository<ServiceUsage, Long> {
    List<ServiceUsage> findAllByOrderByPeriodStartDesc();
}
