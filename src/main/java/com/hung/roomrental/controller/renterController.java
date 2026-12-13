package com.hung.roomrental.controller;

import com.hung.roomrental.entity.renter;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.entity.roomStatus;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.renterRepository;
import com.hung.roomrental.service.RoomSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/renters")
public class renterController {

    @Autowired
    private renterRepository renterRepo;

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private RoomSequenceService roomSequenceService;

    @GetMapping
    public List<renter> getAllRenters() {
        List<renter> renters = renterRepo.findAll();
        for (renter r : renters) {
            if (r.getRoom() != null) {
                r.setRoomNumber(r.getRoom().getRoomNumber());
            }
        }
        return renters;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> createRenter(@RequestBody renter newRenter) {
        try {
            String targetRoomNumber = null;
            if (newRenter.getRoomNumber() != null && !newRenter.getRoomNumber().isBlank()) {
                targetRoomNumber = newRenter.getRoomNumber().trim();
            } else if (newRenter.getRoom() != null && newRenter.getRoom().getRoomNumber() != null) {
                targetRoomNumber = newRenter.getRoom().getRoomNumber().trim();
            }

            if (targetRoomNumber == null || targetRoomNumber.isBlank()) {
                return ResponseEntity.badRequest().body("Vui lòng cung cấp số phòng của khách thuê.");
            }

            room existingRoom = roomRepo.findById(targetRoomNumber).orElse(null);
            if (existingRoom == null) {
                return ResponseEntity.badRequest().body("Phòng trọ mang số " + targetRoomNumber + " không tồn tại!");
            }

            String generatedId = roomSequenceService.allocateRenterIdAndIncrement(targetRoomNumber);

            renter entity = new renter();
            entity.setId(generatedId);
            entity.setFullName(newRenter.getFullName() != null ? newRenter.getFullName().trim() : null);
            entity.setCccdNumber(newRenter.getCccdNumber() != null ? newRenter.getCccdNumber().trim() : null);
            entity.setPhone(newRenter.getPhone() != null && !newRenter.getPhone().isBlank() ? newRenter.getPhone().trim() : null);
            entity.setDob(newRenter.getDob());
            entity.setRoom(existingRoom);
            entity.setRoomNumber(targetRoomNumber);

            renter savedRenter = renterRepo.saveAndFlush(entity);

            if (existingRoom.getStatus() == roomStatus.AVAILABLE) {
                roomRepo.updateRoomStatus(targetRoomNumber, roomStatus.OCCUPIED);
                existingRoom.setStatus(roomStatus.OCCUPIED);
            }

            return ResponseEntity.ok(savedRenter);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteRenter(@PathVariable String id) {
        return renterRepo.findById(id).map(r -> {
            String roomNumber = (r.getRoom() != null) ? r.getRoom().getRoomNumber() : null;

            renterRepo.delete(r);
            renterRepo.flush();

            // Thay thế trigger after_renter_delete
            roomSequenceService.releaseRenterIdAndDecrement(id, roomNumber);

            if (roomNumber != null) {
                long remainingRenters = renterRepo.countRentersInRoom(roomNumber);
                if (remainingRenters == 0) {
                    roomRepo.updateRoomStatus(roomNumber, roomStatus.AVAILABLE);
                }
            }

            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateRenter(
            @PathVariable String id,
            @RequestBody renter updated) {
        try {
            renter r = renterRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy khách thuê."));

            String oldRoomNumber = (r.getRoom() != null) ? r.getRoom().getRoomNumber() : null;
            String newRoomNumber = (updated.getRoomNumber() != null && !updated.getRoomNumber().isBlank())
                    ? updated.getRoomNumber().trim()
                    : oldRoomNumber;

            // Trường hợp 1: Không đổi phòng -> giữ nguyên ID cũ
            if (Objects.equals(oldRoomNumber, newRoomNumber)) {
                r.setFullName(updated.getFullName());
                r.setPhone(updated.getPhone());
                if (updated.getDob() != null) {
                    r.setDob(updated.getDob());
                }
                return ResponseEntity.ok(renterRepo.saveAndFlush(r));
            }

            // Trường hợp 2: Đổi phòng -> thay thế trigger after_renter_update (đổi sang ID mới)
            room targetRoom = roomRepo.findById(newRoomNumber)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng " + newRoomNumber));

            String newId = roomSequenceService.moveRenterRoom(id, oldRoomNumber, newRoomNumber);

            String cccd = r.getCccdNumber();
            java.time.LocalDate dob = (updated.getDob() != null) ? updated.getDob() : r.getDob();

            renterRepo.delete(r);
            renterRepo.flush();

            renter moved = new renter();
            moved.setId(newId);
            moved.setFullName(updated.getFullName());
            moved.setCccdNumber(cccd);
            moved.setPhone(updated.getPhone());
            moved.setDob(dob);
            moved.setRoom(targetRoom);
            moved.setRoomNumber(newRoomNumber);

            renter savedMoved = renterRepo.saveAndFlush(moved);

            if (oldRoomNumber != null && renterRepo.countRentersInRoom(oldRoomNumber) == 0) {
                roomRepo.updateRoomStatus(oldRoomNumber, roomStatus.AVAILABLE);
            }
            if (targetRoom.getStatus() == roomStatus.AVAILABLE) {
                roomRepo.updateRoomStatus(newRoomNumber, roomStatus.OCCUPIED);
            }

            return ResponseEntity.ok(savedMoved);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lỗi máy chủ: " + e.getMessage());
        }
    }
}