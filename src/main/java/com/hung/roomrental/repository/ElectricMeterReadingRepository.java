package com.hung.roomrental.repository;

import com.hung.roomrental.entity.ElectricMeterReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ElectricMeterReadingRepository extends JpaRepository<ElectricMeterReading, Long> {
    Optional<ElectricMeterReading> findByRoomNumberAndBillingMonth(String roomNumber, String billingMonth);
    List<ElectricMeterReading> findByRoomNumberOrderByBillingMonthDesc(String roomNumber);
    List<ElectricMeterReading> findByBillingMonth(String billingMonth);
}