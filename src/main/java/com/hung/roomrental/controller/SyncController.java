package com.hung.roomrental.controller;

import com.hung.roomrental.dto.SyncPushRequest;
import com.hung.roomrental.entity.*;
import com.hung.roomrental.repository.*;
import com.hung.roomrental.service.ElectricMeterService;
import com.hung.roomrental.service.RoomSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
    @Autowired private ElectricMeterService electricMeterService;

    @PostMapping("/push")
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"rooms", "renters", "vehicles", "accounts", "utilityBoard", "payments", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity<?> pushSyncData(@RequestBody SyncPushRequest payload) {
        try {
            if (payload == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Dữ liệu đồng bộ không được để trống"
                ));
            }

            // 1. XỬ LÝ XÓA (Xóa bảng con trước, bảng cha sau + cập nhật lại pool & counter)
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

            // 2. XỬ LÝ THÊM MỚI / CẬP NHẬT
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
                            .orElseThrow(() -> new IllegalArgumentException("Phòng " + targetRoomNumber + " không tồn tại"));
                        r.setRoom(existingRoom);

                        // Nếu chưa có ID hoặc là bản ghi mới từ mobile chưa có trong DB -> cấp ID & tăng current_renters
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
                            .orElseThrow(() -> new IllegalArgumentException("Phòng " + targetRoomNumber + " không tồn tại"));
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
                List<UtilityBill> savedBills = utilityBillRepo.saveAll(payload.getUtilityBills());
                List<UtilityBill> billsToVerify = savedBills.stream()
                        .filter(b -> b.getNewElectricity() != null)
                        .toList();
                if (!billsToVerify.isEmpty()) {
                    if (TransactionSynchronizationManager.isSynchronizationActive()) {
                        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                            @Override
                            public void afterCommit() {
                                electricMeterService.reverifyBillMetersWithAiAsync(billsToVerify);
                            }
                        });
                    } else {
                        electricMeterService.reverifyBillMetersWithAiAsync(billsToVerify);
                    }
                }
            }

            if (payload.getPayments() != null && !payload.getPayments().isEmpty()) {
                paymentRepo.saveAll(payload.getPayments());
            }

            return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Đồng bộ dữ liệu thành công"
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
                "message", "Lỗi đồng bộ: " + e.getMessage()
            ));
        }
    }
}