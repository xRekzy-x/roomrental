package com.hung.roomrental.dto;

import java.math.BigDecimal;

/**
 * Projection tổng tiền đã thanh toán theo phòng (GROUP BY ở DB).
 */
public record RoomPaidSumDto(String roomNumber, BigDecimal totalPaid) {}
