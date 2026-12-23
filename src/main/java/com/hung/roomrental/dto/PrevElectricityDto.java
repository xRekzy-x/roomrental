package com.hung.roomrental.dto;

/**
 * Projection chỉ lấy chỉ số điện tháng trước cho bảng hóa đơn.
 */
public record PrevElectricityDto(String roomNumber, Integer newElectricity) {}
