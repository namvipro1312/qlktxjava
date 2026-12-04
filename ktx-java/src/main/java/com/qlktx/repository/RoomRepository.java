package com.qlktx.repository;

import com.qlktx.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByBuildingIdAndRoomNumber(Long buildingId, String roomNumber);
    Optional<Room> findByRoomNumber(String roomNumber);
    List<Room> findAllByOrderByBuildingIdAscFloorNumberAscRoomNumberAsc();
}
