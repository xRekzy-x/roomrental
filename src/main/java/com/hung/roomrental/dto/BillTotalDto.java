package com.hung.roomrental.dto;

import java.math.BigDecimal;

/**
 * Projection chỉ lấy tổng tiền hóa đơn theo phòng và tháng.
 */
public record BillTotalDto(String roomNumber, BigDecimal totalAmount) {}
