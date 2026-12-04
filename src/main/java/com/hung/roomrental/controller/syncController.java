package com.hung.roomrental.controller;

import com.hung.roomrental.dto.SyncPushRequest;
import com.hung.roomrental.entity.*;
import com.hung.roomrental.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sync")
public class syncController {

    @Autowired private roomRepository roomRepo;
    @Autowired private renterRepository renterRepo;
    @Autowired private vehicleRepository vehicleRepo;
    @Autowired private utilityBillRepository utilityBillRepo;
    @Autowired private paymentRepository paymentRepo;

    @PostMapping("/push")
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<?> pushSyncData(@RequestBody SyncPushRequest payload) {
        try {
            if (payload == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Dữ liệu đồng bộ không được để trống"
                ));
            }
            // 1. XỬ LÝ XÓA (Xóa bảng con trước, bảng cha sau để tránh lỗi Foreign Key)
            if (payload.getDeleted() != null) {
                SyncPushRequest.DeletedRecords del = payload.getDeleted();
                if (del.getPaymentIds() != null && !del.getPaymentIds().isEmpty()) {
                    paymentRepo.deleteAllById(del.getPaymentIds());
                }
                if (del.getUtilityBillIds() != null && !del.getUtilityBillIds().isEmpty()) {
                    utilityBillRepo.deleteAllById(del.getUtilityBillIds());
                }
                if (del.getVehicleIds() != null && !del.getVehicleIds().isEmpty()) {
                    vehicleRepo.deleteAllById(del.getVehicleIds());
                }
                if (del.getRenterIds() != null && !del.getRenterIds().isEmpty()) {
                    renterRepo.deleteAllById(del.getRenterIds());
                }
                if (del.getRoomNumbers() != null && !del.getRoomNumbers().isEmpty()) {
                    roomRepo.deleteAllById(del.getRoomNumbers());
                }
            }

            // 2. XỬ LÝ THÊM MỚI / CẬP NHẬT (Lưu bảng cha trước, bảng con sau)
            // Lưu ý: saveAll() của Spring Data JPA tự động thực hiện Insert nếu chưa có ID/PK, 
            // hoặc Update nếu đã tồn tại bản ghi trong DB.
            if (payload.getRooms() != null && !payload.getRooms().isEmpty()) {
                roomRepo.saveAll(payload.getRooms());
            }
            if (payload.getRenters() != null && !payload.getRenters().isEmpty()) {
                for (renter renter : payload.getRenters()) {
                    String roomNumber = renter.getRoomNumber();
                    if ((roomNumber == null || roomNumber.isBlank()) && renter.getRoom() != null) {
                        roomNumber = renter.getRoom().getRoomNumber();
                    }
                    if (roomNumber != null && !roomNumber.isBlank()) {
                        String targetRoomNumber = roomNumber.trim();
                        room existingRoom = roomRepo.findById(targetRoomNumber)
                            .orElseThrow(() -> new IllegalArgumentException("Phòng " + targetRoomNumber + " không tồn tại"));
                        renter.setRoom(existingRoom);
                    }
                }
                renterRepo.saveAll(payload.getRenters());
            }
            if (payload.getVehicles() != null && !payload.getVehicles().isEmpty()) {
                for (vehicle vehicle : payload.getVehicles()) {
                    String roomNumber = vehicle.getRoomNumber();
                    if ((roomNumber == null || roomNumber.isBlank()) && vehicle.getRoom() != null) {
                        roomNumber = vehicle.getRoom().getRoomNumber();
                    }
                    if (roomNumber != null && !roomNumber.isBlank()) {
                        String targetRoomNumber = roomNumber.trim();
                        room existingRoom = roomRepo.findById(targetRoomNumber)
                            .orElseThrow(() -> new IllegalArgumentException("Phòng " + targetRoomNumber + " không tồn tại"));
                        vehicle.setRoom(existingRoom);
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