package com.hung.roomrental.repository;

import com.hung.roomrental.dto.PaymentSummaryDto;
import com.hung.roomrental.dto.RoomPaidSumDto;
import com.hung.roomrental.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    // TÃ¬m kiáº¿m giao dá»‹ch dá»±a vÃ o ID cá»§a SePay
    Optional<Payment> findByTransactionId(String transactionId);
    List<Payment> findByBillingMonth(String billingMonth);
    Page<Payment> findByBillingMonth(String billingMonth, Pageable pageable);
    List<Payment> findByRoomNumberAndBillingMonth(String roomNumber, String billingMonth);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p")
    BigDecimal sumTotalRevenue();

    @Query("SELECT new com.hung.roomrental.dto.PaymentSummaryDto(COALESCE(SUM(p.amount), 0), COUNT(p)) FROM Payment p")
    PaymentSummaryDto getPaymentSummary();

    @Query("SELECT new com.hung.roomrental.dto.PaymentSummaryDto(COALESCE(SUM(p.amount), 0), COUNT(p)) FROM Payment p WHERE p.billingMonth = :month")
    PaymentSummaryDto getPaymentSummaryByMonth(@Param("month") String month);

    @Query("SELECT new com.hung.roomrental.dto.RoomPaidSumDto(p.roomNumber, SUM(p.amount)) FROM Payment p WHERE p.billingMonth = :month AND p.roomNumber IS NOT NULL GROUP BY p.roomNumber")
    List<RoomPaidSumDto> sumPaidByRoomAndMonth(@Param("month") String month);
}