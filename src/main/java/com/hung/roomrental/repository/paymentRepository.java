package com.hung.roomrental.repository;

import com.hung.roomrental.dto.RoomPaidSumDto;
import com.hung.roomrental.entity.payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface paymentRepository extends JpaRepository<payment, Long> {
    // Tìm kiếm giao dịch dựa vào ID của SePay
    Optional<payment> findByTransactionId(String transactionId);
    List<payment> findByBillingMonth(String billingMonth);
    List<payment> findByRoomNumberAndBillingMonth(String roomNumber, String billingMonth);

    @Query("SELECT new com.hung.roomrental.dto.RoomPaidSumDto(p.roomNumber, SUM(p.amount)) FROM payment p WHERE p.billingMonth = :month AND p.roomNumber IS NOT NULL GROUP BY p.roomNumber")
    List<RoomPaidSumDto> sumPaidByRoomAndMonth(@Param("month") String month);
}