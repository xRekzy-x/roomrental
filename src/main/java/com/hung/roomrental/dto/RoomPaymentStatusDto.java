package com.hung.roomrental.dto;

import java.math.BigDecimal;

/**
 * DTO phản hồi trạng thái thanh toán của từng phòng.
 */
public record RoomPaymentStatusDto(
        String roomNumber,
        BigDecimal price,
        BigDecimal totalPaid,
        boolean isPaid
) {}
