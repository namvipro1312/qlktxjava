package com.qlktx.repository;

import com.qlktx.entity.OccupancyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OccupancyRecordRepository extends JpaRepository<OccupancyRecord, Long> {
    Optional<OccupancyRecord> findByContractId(Long contractId);
}
