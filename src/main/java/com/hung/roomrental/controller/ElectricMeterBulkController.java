package com.hung.roomrental.controller;

import com.hung.roomrental.entity.ElectricMeterReading;
import com.hung.roomrental.service.ElectricMeterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/electric-meters")
@RequiredArgsConstructor
public class ElectricMeterBulkController {

    private final ElectricMeterService electricMeterService;

    @GetMapping
    public ResponseEntity<List<ElectricMeterReading>> getAllByMonth(
            @RequestParam("month") String billingMonth
    ) {
        return ResponseEntity.ok(electricMeterService.getByMonth(billingMonth));
    }
}