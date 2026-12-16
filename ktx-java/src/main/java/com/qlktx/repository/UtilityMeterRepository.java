package com.qlktx.repository;

import com.qlktx.entity.UtilityMeter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UtilityMeterRepository extends JpaRepository<UtilityMeter, Long> {
    List<UtilityMeter> findAllByOrderByMeterCodeAsc();
    boolean existsByMeterCodeAndIdNot(String meterCode, Long id);
    boolean existsByServiceIdAndIsActiveTrue(Long serviceId);
}
