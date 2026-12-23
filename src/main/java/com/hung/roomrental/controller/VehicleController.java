package com.hung.roomrental.controller;

import com.hung.roomrental.dto.VehicleSummaryDto;
import com.hung.roomrental.entity.Room;
import com.hung.roomrental.entity.Vehicle;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.VehicleRepository;
import com.hung.roomrental.service.RoomSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    @Autowired
    private VehicleRepository vehicleRepo;

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private RoomSequenceService roomSequenceService;

    @GetMapping
    @Cacheable("vehicles")
    public List<VehicleSummaryDto> getAllVehicles() {
        return vehicleRepo.findAllVehicleSummaries();
    }

    @PostMapping
    @Transactional
    @CacheEvict(value = { "vehicles", "rooms" }, allEntries = true)
    public ResponseEntity<?> createVehicle(@RequestBody Vehicle newVehicle) {
        try {
            if (newVehicle.getPlateNumber() == null || newVehicle.getPlateNumber().isBlank()) {
                return ResponseEntity.badRequest().body("Vui lòng cung cấp biển số xe hợp lệ.");
            }

            String targetRoomNumber = null;
            if (newVehicle.getRoomNumber() != null && !newVehicle.getRoomNumber().isBlank()) {
                targetRoomNumber = newVehicle.getRoomNumber().trim();
            } else if (newVehicle.getRoom() != null && newVehicle.getRoom().getRoomNumber() != null) {
                targetRoomNumber = newVehicle.getRoom().getRoomNumber().trim();
            }

            if (targetRoomNumber == null || targetRoomNumber.isBlank()) {
                return ResponseEntity.badRequest().body("Vui lòng cung cấp số phòng sở hữu phương tiện.");
            }

            Room existingRoom = roomRepo.findById(targetRoomNumber).orElse(null);
            if (existingRoom == null) {
                return ResponseEntity.badRequest().body("Phòng trọ mang số " + targetRoomNumber + " không tồn tại!");
            }

            String generatedId = roomSequenceService.allocateVehicleIdAndIncrement(targetRoomNumber);

            Vehicle entity = new Vehicle();
            entity.setId(generatedId);
            entity.setPlateNumber(newVehicle.getPlateNumber().trim());
            entity.setVehicleType(newVehicle.getVehicleType() != null && !newVehicle.getVehicleType().isBlank()
                    ? newVehicle.getVehicleType().trim()
                    : null);
            entity.setRoom(existingRoom);
            entity.setRoomNumber(targetRoomNumber);

            Vehicle savedVehicle = vehicleRepo.saveAndFlush(entity);
            return ResponseEntity.ok(savedVehicle);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Transactional
    @CacheEvict(value = { "vehicles", "rooms" }, allEntries = true)
    public ResponseEntity<?> deleteVehicle(@PathVariable String id) {
        return vehicleRepo.findById(id).map(v -> {
            String roomNumber = (v.getRoom() != null) ? v.getRoom().getRoomNumber() : null;

            vehicleRepo.delete(v);
            vehicleRepo.flush();

            // Thay thế trigger after_vehicle_delete
            roomSequenceService.releaseVehicleIdAndDecrement(id, roomNumber);

            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Transactional
    @CacheEvict(value = { "vehicles", "rooms" }, allEntries = true)
    public ResponseEntity<?> updateVehicle(
            @PathVariable String id,
            @RequestBody Vehicle updated) {
        try {
            Vehicle v = vehicleRepo.findById(id).orElse(null);
            if (v == null) {
                return ResponseEntity.notFound().build();
            }

            String oldRoomNumber = (v.getRoom() != null) ? v.getRoom().getRoomNumber() : null;
            String newRoomNumber = (updated.getRoomNumber() != null && !updated.getRoomNumber().isBlank())
                    ? updated.getRoomNumber().trim()
                    : oldRoomNumber;

            // Trường hợp 1: Không đổi phòng
            if (Objects.equals(oldRoomNumber, newRoomNumber)) {
                v.setPlateNumber(updated.getPlateNumber());
                v.setVehicleType(updated.getVehicleType());
                return ResponseEntity.ok(vehicleRepo.saveAndFlush(v));
            }

            // Trường hợp 2: Đổi phòng -> thay thế trigger after_vehicle_update
            Room targetRoom = roomRepo.findById(newRoomNumber)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng " + newRoomNumber));

            String newId = roomSequenceService.moveVehicleRoom(id, oldRoomNumber, newRoomNumber);

            vehicleRepo.delete(v);
            vehicleRepo.flush();

            Vehicle moved = new Vehicle();
            moved.setId(newId);
            moved.setPlateNumber(updated.getPlateNumber());
            moved.setVehicleType(updated.getVehicleType());
            moved.setRoom(targetRoom);
            moved.setRoomNumber(newRoomNumber);

            return ResponseEntity.ok(vehicleRepo.saveAndFlush(moved));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }
}