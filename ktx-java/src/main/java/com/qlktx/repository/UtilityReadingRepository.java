package com.qlktx.repository;

import com.qlktx.entity.UtilityReading;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UtilityReadingRepository extends JpaRepository<UtilityReading, Long> {
    List<UtilityReading> findAllByOrderByReadingDateDesc();
    Optional<UtilityReading> findTopByMeterIdOrderByReadingDateDesc(Long meterId);
    boolean existsByMeterId(Long meterId);
}
