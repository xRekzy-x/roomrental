package com.hung.roomrental.repository;

import com.hung.roomrental.dto.RoomPriceDto;
import com.hung.roomrental.dto.RoomSummaryDto;
import com.hung.roomrental.entity.Room;
import com.hung.roomrental.entity.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, String> {
    Optional<Room> findByRoomNumber(String roomNumber);

    List<Room> findByStatus(RoomStatus status);

    @Query("SELECT new com.hung.roomrental.dto.RoomSummaryDto(r.roomNumber, r.area, r.price, r.currentRenters, r.currentVehicles, r.status) FROM Room r")
    List<RoomSummaryDto> findAllRoomSummaries();

    @Query("SELECT new com.hung.roomrental.dto.RoomPriceDto(r.roomNumber, r.price) FROM Room r")
    List<RoomPriceDto> findAllRoomPrices();

    @Modifying
    @Transactional
    @Query("UPDATE Room r SET r.status = :status WHERE r.roomNumber = :roomNumber")
    void updateRoomStatus(@Param("roomNumber") String roomNumber, @Param("status") RoomStatus status);
}