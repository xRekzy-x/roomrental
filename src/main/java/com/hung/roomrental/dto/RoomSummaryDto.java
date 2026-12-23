package com.hung.roomrental.dto;

import com.hung.roomrental.entity.RoomStatus;
import java.math.BigDecimal;

/**
 * Projection nháº¹ cho danh sÃ¡ch phÃ²ng trá» (bá» qua counters vÃ  quan há»‡ JPA).
 */
public record RoomSummaryDto(
        String roomNumber,
        Double area,
        BigDecimal price,
        Integer currentRenters,
        Integer currentVehicles,
        RoomStatus status
) {}
