package com.hung.roomrental.dto;

/**
 * Projection nhẹ cho chỉ số đồng hồ điện trên bảng hóa đơn.
 */
public record MeterBoardDto(String roomNumber, Integer meterValue, String imageUrl) {}
