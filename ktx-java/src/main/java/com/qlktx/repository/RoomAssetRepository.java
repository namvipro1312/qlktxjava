package com.qlktx.repository;

import com.qlktx.entity.RoomAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomAssetRepository extends JpaRepository<RoomAsset, Long> {
    List<RoomAsset> findAllByOrderByIdDesc();
    List<RoomAsset> findByRoomIdOrderByIdAsc(Long roomId);
}
