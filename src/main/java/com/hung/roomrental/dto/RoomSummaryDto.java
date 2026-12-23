package com.hung.roomrental.dto;

import com.hung.roomrental.entity.roomStatus;
import java.math.BigDecimal;

/**
 * Projection nhẹ cho danh sách phòng trọ (bỏ qua counters và quan hệ JPA).
 */
public record RoomSummaryDto(
        String roomNumber,
        Double area,
        BigDecimal price,
        Integer currentRenters,
        Integer currentVehicles,
        roomStatus status
) {}
