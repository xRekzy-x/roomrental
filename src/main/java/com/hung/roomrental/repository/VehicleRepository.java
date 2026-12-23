package com.hung.roomrental.repository;

import com.hung.roomrental.dto.VehicleSummaryDto;
import com.hung.roomrental.entity.Vehicle;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {
    @Query("SELECT new com.hung.roomrental.dto.VehicleSummaryDto(v.id, v.plateNumber, v.vehicleType, rm.roomNumber) " +
            "FROM Vehicle v LEFT JOIN v.room rm ORDER BY v.id ASC")
    List<VehicleSummaryDto> findAllVehicleSummaries();

    Optional<Vehicle> findByPlateNumber(String plateNumber);

    @EntityGraph(attributePaths = { "room" })
    List<Vehicle> findByRoomRoomNumber(String roomNumber);

    @Override
    @EntityGraph(attributePaths = { "room" })
    List<Vehicle> findAll();

    @Override
    @EntityGraph(attributePaths = { "room" })
    Optional<Vehicle> findById(String id);

    @Override
    @EntityGraph(attributePaths = { "room" })
    List<Vehicle> findAllById(Iterable<String> ids);

    // ÄÃƒ Sá»¬A: ThÃªm clearAutomatically vÃ  flushAutomatically Ä‘á»ƒ Ã©p
    // Hibernate xÃ³a cache sau khi ghi
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO vehicle (id, plate_number, vehicle_type, room_number) VALUES (:id, :plateNumber, :vehicleType, :roomNumber)", nativeQuery = true)
    void insertVehicleNative(
            @Param("id") String id,
            @Param("plateNumber") String plateNumber,
            @Param("vehicleType") String vehicleType,
            @Param("roomNumber") String roomNumber);
}