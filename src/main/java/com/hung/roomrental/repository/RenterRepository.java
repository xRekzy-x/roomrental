package com.hung.roomrental.repository;

import com.hung.roomrental.dto.RenterSummaryDto;
import com.hung.roomrental.entity.Renter;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RenterRepository extends JpaRepository<Renter, String> {

    @Query("SELECT new com.hung.roomrental.dto.RenterSummaryDto(r.id, r.fullName, r.cccdNumber, r.phone, r.dob, rm.roomNumber) "
            +
            "FROM Renter r LEFT JOIN r.room rm ORDER BY r.id ASC")
    List<RenterSummaryDto> findAllRenterSummaries();

    @Override
    @EntityGraph(attributePaths = { "room" })
    List<Renter> findAll();

    @Override
    @EntityGraph(attributePaths = { "room" })
    Optional<Renter> findById(String id);

    @Override
    @EntityGraph(attributePaths = { "room" })
    List<Renter> findAllById(Iterable<String> ids);

    Optional<Renter> findByCccdNumber(String cccdNumber);

    @EntityGraph(attributePaths = { "room" })
    List<Renter> findByRoomRoomNumber(String roomNumber);

    @Query("SELECT COUNT(r) FROM Renter r WHERE r.room.roomNumber = :roomNumber")
    long countRentersInRoom(@Param("roomNumber") String roomNumber);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO renter (full_name, cccd_number, phone, dob, room_number) VALUES (:fullName, :cccdNumber, :phone, :dob, :roomNumber)", nativeQuery = true)
    void insertRenterNative(
            @Param("fullName") String fullName,
            @Param("cccdNumber") String cccdNumber,
            @Param("phone") String phone,
            @Param("dob") String dob,
            @Param("roomNumber") String roomNumber);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO renter (id, full_name, cccd_number, phone, dob, room_number) VALUES (:id, :fullName, :cccdNumber, :phone, :dob, :roomNumber)", nativeQuery = true)
    void insertRenterNative(
            @Param("id") String id,
            @Param("fullName") String fullName,
            @Param("cccdNumber") String cccdNumber,
            @Param("phone") String phone,
            @Param("dob") String dob,
            @Param("roomNumber") String roomNumber);
}
