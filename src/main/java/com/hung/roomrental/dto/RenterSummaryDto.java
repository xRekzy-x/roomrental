package com.hung.roomrental.dto;

import java.time.LocalDate;

public record RenterSummaryDto(
                String id,
                String fullName,
                String cccdNumber,
                String phone,
                LocalDate dob,
                String roomNumber) {
}
