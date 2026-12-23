package com.hung.roomrental.controller;

import com.hung.roomrental.dto.MeterBoardDto;
import com.hung.roomrental.dto.PrevElectricityDto;
import com.hung.roomrental.dto.RoomSummaryDto;
import com.hung.roomrental.entity.ElectricMeterReading;
import com.hung.roomrental.repository.ElectricMeterReadingRepository;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

import com.hung.roomrental.entity.UtilityBill;
import com.hung.roomrental.entity.Room;
import com.hung.roomrental.repository.UtilityBillRepository;
import com.hung.roomrental.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;


@RestController
@RequestMapping("/api/utility-bills")
public class UtilityBillController {

    @Autowired
    private UtilityBillRepository billRepo;

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private ElectricMeterReadingRepository meterRepo;

    @GetMapping
    public List<UtilityBill> getAllBills(@RequestParam(value = "month", required = false) String month) {
        if (month != null && !month.isBlank()) {
            return billRepo.findByBillingMonth(month);
        }
        return billRepo.findAll();
    }

    @GetMapping("/room/{roomNumber}/month/{month}")
    public ResponseEntity<UtilityBill> getBillByRoomAndMonth(
            @PathVariable String roomNumber,
            @PathVariable String month) {
        return billRepo.findByRoomNumberAndBillingMonth(roomNumber, month)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/suggest-previous/{roomNumber}")
    public ResponseEntity<?> suggestPreviousReadings(
            @PathVariable String roomNumber,
            @RequestParam("month") String currentMonth) {
        try {
            // XÃ¡c Ä‘á»‹nh ká»³ thÃ¡ng liá»n trÆ°á»›c
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate date = LocalDate.parse(currentMonth + "-01", formatter).minusMonths(1);
            String prevMonth = date.format(DateTimeFormatter.ofPattern("yyyy-MM"));

            Optional<UtilityBill> prevBill = billRepo.findByRoomNumberAndBillingMonth(roomNumber, prevMonth);
            
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            if (prevBill.isPresent()) {
                response.put("oldElectricity", prevBill.get().getNewElectricity());
            } else {
                response.put("oldElectricity", 0);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lá»—i Ä‘á»‹nh dáº¡ng ká»³ hÃ³a Ä‘Æ¡n: " + e.getMessage());
        }
    }

    @PostMapping
    @CacheEvict(value = {"utilityBoard", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity<?> createOrUpdateBill(@RequestBody UtilityBill newBill) {
        if (newBill.getRoomNumber() == null || newBill.getRoomNumber().isBlank()) {
            return ResponseEntity.badRequest().body("Sá»‘ phÃ²ng khÃ´ng Ä‘Æ°á»£c bá» trá»‘ng.");
        }
        if (newBill.getBillingMonth() == null || newBill.getBillingMonth().isBlank()) {
            return ResponseEntity.badRequest().body("ThÃ¡ng thanh toÃ¡n khÃ´ng Ä‘Æ°á»£c bá» trá»‘ng.");
        }

        Room r = roomRepo.findById(newBill.getRoomNumber()).orElse(null);
        if (r == null) {
            return ResponseEntity.badRequest().body("PhÃ²ng trá» khÃ´ng tá»“n táº¡i.");
        }

        if (newBill.getRoomPrice() == null) {
            newBill.setRoomPrice(r.getPrice());
        }

        Optional<UtilityBill> existingOpt = billRepo.findByRoomNumberAndBillingMonth(newBill.getRoomNumber(), newBill.getBillingMonth());
        
        UtilityBill billToSave;
        if (existingOpt.isPresent()) {
            UtilityBill existing = existingOpt.get();
            existing.setOldElectricity(newBill.getOldElectricity());
            existing.setNewElectricity(newBill.getNewElectricity());
            existing.setElectricityFee(newBill.getElectricityFee());
            existing.setWaterFee(newBill.getWaterFee());
            existing.setInternetFee(newBill.getInternetFee());
            existing.setWashingMachineFee(newBill.getWashingMachineFee());
            existing.setOtherFee(newBill.getOtherFee());
            existing.setRoomPrice(newBill.getRoomPrice());
            billToSave = existing;
        } else {
            billToSave = newBill;
        }

        UtilityBill saved = billRepo.save(billToSave);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @CacheEvict(value = {"utilityBoard", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity<?> deleteBill(@PathVariable Long id) {
        return billRepo.findById(id).map(b -> {
            billRepo.delete(b);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    // ThÃªm endpoint tráº£ vá» toÃ n bá»™ dá»¯ liá»‡u cho báº£ng HÃ³a Ä‘Æ¡n chá»‰ trong 1 request:
    @GetMapping("/board")
    @Cacheable(value = "utilityBoard", key = "#month")
    public ResponseEntity<Map<String, Object>> getUtilityBoard(@RequestParam("month") String month) {
        String prevMonth = YearMonth.parse(month).minusMonths(1).toString();

        List<RoomSummaryDto> rooms = roomRepo.findAllRoomSummaries();
        List<UtilityBill> bills = billRepo.findByBillingMonth(month);
        List<PrevElectricityDto> prevBills = billRepo.findPrevElectricityByMonth(prevMonth);
        List<MeterBoardDto> meters = meterRepo.findBoardMetersByMonth(month);

        Map<String, Object> result = new HashMap<>();
        result.put("rooms", rooms);
        result.put("bills", bills);
        result.put("prevBills", prevBills);
        result.put("meters", meters);

        return ResponseEntity.ok(result);
    }
}