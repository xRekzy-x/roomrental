package com.hung.roomrental.controller;

import com.hung.roomrental.entity.Renter;
import com.hung.roomrental.entity.Room;
import com.hung.roomrental.entity.RoomStatus;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.RenterRepository;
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
@RequestMapping("/api/renters")
public class RenterController {

    @Autowired
    private RenterRepository renterRepo;

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private RoomSequenceService roomSequenceService;

    @GetMapping
    @Cacheable("renters")
    public List<Renter> getAllRenters() {
        List<Renter> renters = renterRepo.findAll();
        for (Renter r : renters) {
            if (r.getRoom() != null) {
                r.setRoomNumber(r.getRoom().getRoomNumber());
            }
        }
        return renters;
    }

    @PostMapping
    @Transactional
    @CacheEvict(value = {"renters", "rooms", "utilityBoard"}, allEntries = true)
    public ResponseEntity<?> createRenter(@RequestBody Renter newRenter) {
        try {
            String targetRoomNumber = null;
            if (newRenter.getRoomNumber() != null && !newRenter.getRoomNumber().isBlank()) {
                targetRoomNumber = newRenter.getRoomNumber().trim();
            } else if (newRenter.getRoom() != null && newRenter.getRoom().getRoomNumber() != null) {
                targetRoomNumber = newRenter.getRoom().getRoomNumber().trim();
            }

            if (targetRoomNumber == null || targetRoomNumber.isBlank()) {
                return ResponseEntity.badRequest().body("Vui lÃ²ng cung cáº¥p sá»‘ phÃ²ng cá»§a khÃ¡ch thuÃª.");
            }

            Room existingRoom = roomRepo.findById(targetRoomNumber).orElse(null);
            if (existingRoom == null) {
                return ResponseEntity.badRequest().body("PhÃ²ng trá» mang sá»‘ " + targetRoomNumber + " khÃ´ng tá»“n táº¡i!");
            }

            String generatedId = roomSequenceService.allocateRenterIdAndIncrement(targetRoomNumber);

            Renter entity = new Renter();
            entity.setId(generatedId);
            entity.setFullName(newRenter.getFullName() != null ? newRenter.getFullName().trim() : null);
            entity.setCccdNumber(newRenter.getCccdNumber() != null ? newRenter.getCccdNumber().trim() : null);
            entity.setPhone(newRenter.getPhone() != null && !newRenter.getPhone().isBlank() ? newRenter.getPhone().trim() : null);
            entity.setDob(newRenter.getDob());
            entity.setRoom(existingRoom);
            entity.setRoomNumber(targetRoomNumber);

            Renter savedRenter = renterRepo.saveAndFlush(entity);

            if (existingRoom.getStatus() == RoomStatus.AVAILABLE) {
                roomRepo.updateRoomStatus(targetRoomNumber, RoomStatus.OCCUPIED);
                existingRoom.setStatus(RoomStatus.OCCUPIED);
            }

            return ResponseEntity.ok(savedRenter);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Lá»—i mÃ¡y chá»§: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Transactional
    @CacheEvict(value = {"renters", "rooms", "utilityBoard"}, allEntries = true)
    public ResponseEntity<?> deleteRenter(@PathVariable String id) {
        return renterRepo.findById(id).map(r -> {
            String roomNumber = (r.getRoom() != null) ? r.getRoom().getRoomNumber() : null;

            renterRepo.delete(r);
            renterRepo.flush();

            // Thay tháº¿ trigger after_renter_delete
            roomSequenceService.releaseRenterIdAndDecrement(id, roomNumber);

            if (roomNumber != null) {
                long remainingRenters = renterRepo.countRentersInRoom(roomNumber);
                if (remainingRenters == 0) {
                    roomRepo.updateRoomStatus(roomNumber, RoomStatus.AVAILABLE);
                }
            }

            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Transactional
    @CacheEvict(value = {"renters", "rooms", "utilityBoard"}, allEntries = true)
    public ResponseEntity<?> updateRenter(
            @PathVariable String id,
            @RequestBody Renter updated) {
        try {
            Renter r = renterRepo.findById(id)
                    .orElseThrow(() -> new RuntimeException("KhÃ´ng tÃ¬m tháº¥y khÃ¡ch thuÃª."));

            String oldRoomNumber = (r.getRoom() != null) ? r.getRoom().getRoomNumber() : null;
            String newRoomNumber = (updated.getRoomNumber() != null && !updated.getRoomNumber().isBlank())
                    ? updated.getRoomNumber().trim()
                    : oldRoomNumber;

            // TrÆ°á»ng há»£p 1: KhÃ´ng Ä‘á»•i phÃ²ng -> giá»¯ nguyÃªn ID cÅ©
            if (Objects.equals(oldRoomNumber, newRoomNumber)) {
                r.setFullName(updated.getFullName());
                r.setPhone(updated.getPhone());
                if (updated.getDob() != null) {
                    r.setDob(updated.getDob());
                }
                return ResponseEntity.ok(renterRepo.saveAndFlush(r));
            }

            // TrÆ°á»ng há»£p 2: Äá»•i phÃ²ng -> thay tháº¿ trigger after_renter_update (Ä‘á»•i sang ID má»›i)
            Room targetRoom = roomRepo.findById(newRoomNumber)
                    .orElseThrow(() -> new RuntimeException("KhÃ´ng tÃ¬m tháº¥y phÃ²ng " + newRoomNumber));

            String newId = roomSequenceService.moveRenterRoom(id, oldRoomNumber, newRoomNumber);

            String cccd = r.getCccdNumber();
            java.time.LocalDate dob = (updated.getDob() != null) ? updated.getDob() : r.getDob();

            renterRepo.delete(r);
            renterRepo.flush();

            Renter moved = new Renter();
            moved.setId(newId);
            moved.setFullName(updated.getFullName());
            moved.setCccdNumber(cccd);
            moved.setPhone(updated.getPhone());
            moved.setDob(dob);
            moved.setRoom(targetRoom);
            moved.setRoomNumber(newRoomNumber);

            Renter savedMoved = renterRepo.saveAndFlush(moved);

            if (oldRoomNumber != null && renterRepo.countRentersInRoom(oldRoomNumber) == 0) {
                roomRepo.updateRoomStatus(oldRoomNumber, RoomStatus.AVAILABLE);
            }
            if (targetRoom.getStatus() == RoomStatus.AVAILABLE) {
                roomRepo.updateRoomStatus(newRoomNumber, RoomStatus.OCCUPIED);
            }

            return ResponseEntity.ok(savedMoved);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Lá»—i mÃ¡y chá»§: " + e.getMessage());
        }
    }
}