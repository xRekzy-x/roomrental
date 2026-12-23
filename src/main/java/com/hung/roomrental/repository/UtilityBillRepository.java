package com.hung.roomrental.repository;

import com.hung.roomrental.dto.BillTotalDto;
import com.hung.roomrental.dto.PrevElectricityDto;
import com.hung.roomrental.entity.UtilityBill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilityBillRepository extends JpaRepository<UtilityBill, Long> {
    Optional<UtilityBill> findByRoomNumberAndBillingMonth(String roomNumber, String billingMonth);
    List<UtilityBill> findByBillingMonth(String billingMonth);
    Page<UtilityBill> findByBillingMonth(String billingMonth, Pageable pageable);

    @Query("SELECT new com.hung.roomrental.dto.PrevElectricityDto(u.roomNumber, u.newElectricity) FROM UtilityBill u WHERE u.billingMonth = :month")
    List<PrevElectricityDto> findPrevElectricityByMonth(@Param("month") String month);

    @Query("SELECT new com.hung.roomrental.dto.BillTotalDto(u.roomNumber, u.totalAmount) FROM UtilityBill u WHERE u.billingMonth = :month AND u.totalAmount IS NOT NULL")
    List<BillTotalDto> findBillTotalsByMonth(@Param("month") String month);
}