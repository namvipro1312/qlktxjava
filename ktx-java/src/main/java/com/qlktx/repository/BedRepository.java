package com.qlktx.repository;

import com.qlktx.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BedRepository extends JpaRepository<Bed, Long> {
    List<Bed> findByRoomId(Long roomId);
    Optional<Bed> findByRoomIdAndBedNumber(Long roomId, String bedNumber);
    long countByStatus(String status);
    List<Bed> findByStatus(String status);
}
