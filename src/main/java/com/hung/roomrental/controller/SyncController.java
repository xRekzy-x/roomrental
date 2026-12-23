package com.hung.roomrental.controller;

import com.hung.roomrental.dto.SyncPushRequest;
import com.hung.roomrental.entity.*;
import com.hung.roomrental.repository.*;
import com.hung.roomrental.service.RoomSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/sync")
public class SyncController {

    @Autowired private RoomRepository roomRepo;
    @Autowired private RenterRepository renterRepo;
    @Autowired private VehicleRepository vehicleRepo;
    @Autowired private UtilityBillRepository utilityBillRepo;
    @Autowired private PaymentRepository paymentRepo;
    @Autowired private RoomSequenceService roomSequenceService;

    @PostMapping("/push")
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"rooms", "renters", "vehicles", "accounts", "utilityBoard", "payments", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity<?> pushSyncData(@RequestBody SyncPushRequest payload) {
        try {
            if (payload == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Dá»¯ liá»‡u Ä‘á»“ng bá»™ khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng"
                ));
            }

            // 1. Xá»¬ LÃ XÃ“A (XÃ³a báº£ng con trÆ°á»›c, báº£ng cha sau + cáº­p nháº­t láº¡i pool & counter)
            if (payload.getDeleted() != null) {
                SyncPushRequest.DeletedRecords del = payload.getDeleted();
                if (del.getPaymentIds() != null && !del.getPaymentIds().isEmpty()) {
                    paymentRepo.deleteAllById(del.getPaymentIds());
                }
                if (del.getUtilityBillIds() != null && !del.getUtilityBillIds().isEmpty()) {
                    utilityBillRepo.deleteAllById(del.getUtilityBillIds());
                }
                if (del.getVehicleIds() != null && !del.getVehicleIds().isEmpty()) {
                    vehicleRepo.findAllById(del.getVehicleIds()).forEach(v ->
                        roomSequenceService.releaseVehicleIdAndDecrement(v.getId(), v.getRoomNumber())
                    );
                    vehicleRepo.deleteAllById(del.getVehicleIds());
                }
                if (del.getRenterIds() != null && !del.getRenterIds().isEmpty()) {
                    renterRepo.findAllById(del.getRenterIds()).forEach(r ->
                        roomSequenceService.releaseRenterIdAndDecrement(r.getId(), r.getRoomNumber())
                    );
                    renterRepo.deleteAllById(del.getRenterIds());
                }
                if (del.getRoomNumbers() != null && !del.getRoomNumbers().isEmpty()) {
                    roomRepo.deleteAllById(del.getRoomNumbers());
                }
            }

            // 2. Xá»¬ LÃ THÃŠM Má»šI / Cáº¬P NHáº¬T
            if (payload.getRooms() != null && !payload.getRooms().isEmpty()) {
                for (Room rm : payload.getRooms()) {
                    if (rm.getCurrentRenters() == null) rm.setCurrentRenters(0);
                    if (rm.getCurrentVehicles() == null) rm.setCurrentVehicles(0);
                    if (rm.getRenterSeqCounter() == null) rm.setRenterSeqCounter(0);
                    if (rm.getVehicleSeqCounter() == null) rm.setVehicleSeqCounter(0);
                }
                roomRepo.saveAll(payload.getRooms());
            }

            if (payload.getRenters() != null && !payload.getRenters().isEmpty()) {
                for (Renter r : payload.getRenters()) {
                    String roomNumber = r.getRoomNumber();
                    if ((roomNumber == null || roomNumber.isBlank()) && r.getRoom() != null) {
                        roomNumber = r.getRoom().getRoomNumber();
                    }
                    if (roomNumber != null && !roomNumber.isBlank()) {
                        String targetRoomNumber = roomNumber.trim();
                        Room existingRoom = roomRepo.findById(targetRoomNumber)
                            .orElseThrow(() -> new IllegalArgumentException("PhÃ²ng " + targetRoomNumber + " khÃ´ng tá»“n táº¡i"));
                        r.setRoom(existingRoom);

                        // Náº¿u chÆ°a cÃ³ ID hoáº·c lÃ  báº£n ghi má»›i tá»« mobile chÆ°a cÃ³ trong DB -> cáº¥p ID & tÄƒng current_renters
                        if (r.getId() == null || r.getId().isBlank()) {
                            r.setId(roomSequenceService.allocateRenterIdAndIncrement(targetRoomNumber));
                        } else {
                            Renter oldRenter = renterRepo.findById(r.getId()).orElse(null);
                            if (oldRenter == null) {
                                roomSequenceService.allocateRenterIdAndIncrement(targetRoomNumber);
                            } else if (!Objects.equals(oldRenter.getRoomNumber(), targetRoomNumber)) {
                                String newId = roomSequenceService.moveRenterRoom(oldRenter.getId(), oldRenter.getRoomNumber(), targetRoomNumber);
                                renterRepo.delete(oldRenter);
                                renterRepo.flush();
                                r.setId(newId);
                            }
                        }
                    }
                }
                renterRepo.saveAll(payload.getRenters());
            }

            if (payload.getVehicles() != null && !payload.getVehicles().isEmpty()) {
                for (Vehicle v : payload.getVehicles()) {
                    String roomNumber = v.getRoomNumber();
                    if ((roomNumber == null || roomNumber.isBlank()) && v.getRoom() != null) {
                        roomNumber = v.getRoom().getRoomNumber();
                    }
                    if (roomNumber != null && !roomNumber.isBlank()) {
                        String targetRoomNumber = roomNumber.trim();
                        Room existingRoom = roomRepo.findById(targetRoomNumber)
                            .orElseThrow(() -> new IllegalArgumentException("PhÃ²ng " + targetRoomNumber + " khÃ´ng tá»“n táº¡i"));
                        v.setRoom(existingRoom);

                        if (v.getId() == null || v.getId().isBlank()) {
                            v.setId(roomSequenceService.allocateVehicleIdAndIncrement(targetRoomNumber));
                        } else {
                            Vehicle oldVehicle = vehicleRepo.findById(v.getId()).orElse(null);
                            if (oldVehicle == null) {
                                roomSequenceService.allocateVehicleIdAndIncrement(targetRoomNumber);
                            } else if (!Objects.equals(oldVehicle.getRoomNumber(), targetRoomNumber)) {
                                String newId = roomSequenceService.moveVehicleRoom(oldVehicle.getId(), oldVehicle.getRoomNumber(), targetRoomNumber);
                                vehicleRepo.delete(oldVehicle);
                                vehicleRepo.flush();
                                v.setId(newId);
                            }
                        }
                    }
                }
                vehicleRepo.saveAll(payload.getVehicles());
            }

            if (payload.getUtilityBills() != null && !payload.getUtilityBills().isEmpty()) {
                utilityBillRepo.saveAll(payload.getUtilityBills());
            }

            if (payload.getPayments() != null && !payload.getPayments().isEmpty()) {
                paymentRepo.saveAll(payload.getPayments());
            }

            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Äá»“ng bá»™ dá»¯ liá»‡u thÃ nh cÃ´ng"
            ));
        } catch (IllegalArgumentException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return ResponseEntity.status(500).body(Map.of(
                "status", "error",
                "message", "Lá»—i Ä‘á»“ng bá»™: " + e.getMessage()
            ));
        }
    }
}