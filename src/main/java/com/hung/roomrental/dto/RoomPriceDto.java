package com.hung.roomrental.dto;

import java.math.BigDecimal;

/**
 * Projection chỉ lấy giá phòng cho tính toán trạng thái thanh toán.
 */
public record RoomPriceDto(String roomNumber, BigDecimal price) {}
