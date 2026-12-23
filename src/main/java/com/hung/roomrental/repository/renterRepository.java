package com.hung.roomrental.repository;

import com.hung.roomrental.entity.renter;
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
public interface renterRepository extends JpaRepository<renter, String> {

    @Override
    @EntityGraph(attributePaths = {"room"})
    List<renter> findAll();

    @Override
    @EntityGraph(attributePaths = {"room"})
    Optional<renter> findById(String id);

    @Override
    @EntityGraph(attributePaths = {"room"})
    List<renter> findAllById(Iterable<String> ids);

    Optional<renter> findByCccdNumber(String cccdNumber);

    @EntityGraph(attributePaths = {"room"})
    List<renter> findByRoomRoomNumber(String roomNumber);

    @Query("SELECT COUNT(r) FROM renter r WHERE r.room.roomNumber = :roomNumber")
    long countRentersInRoom(@Param("roomNumber") String roomNumber);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO renter (full_name, cccd_number, phone, dob, room_number) VALUES (:fullName, :cccdNumber, :phone, :dob, :roomNumber)", nativeQuery = true)
    void insertRenterNative(
        @Param("fullName") String fullName,
        @Param("cccdNumber") String cccdNumber,
        @Param("phone") String phone,
        @Param("dob") String dob,
        @Param("roomNumber") String roomNumber
    );

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO renter (id, full_name, cccd_number, phone, dob, room_number) VALUES (:id, :fullName, :cccdNumber, :phone, :dob, :roomNumber)", nativeQuery = true)
    void insertRenterNative(
        @Param("id") String id,
        @Param("fullName") String fullName,
        @Param("cccdNumber") String cccdNumber,
        @Param("phone") String phone,
        @Param("dob") String dob,
        @Param("roomNumber") String roomNumber
    );
}
