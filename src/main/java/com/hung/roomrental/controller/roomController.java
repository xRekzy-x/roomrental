package com.hung.roomrental.controller;

import com.hung.roomrental.dto.RoomSummaryDto;
import com.hung.roomrental.entity.renter;
import com.hung.roomrental.entity.room;
import com.hung.roomrental.entity.roomStatus;
import com.hung.roomrental.entity.vehicle;
import com.hung.roomrental.repository.RoomRepository;
import com.hung.roomrental.repository.renterRepository;
import com.hung.roomrental.repository.vehicleRepository;
import com.hung.roomrental.service.RoomSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class roomController {

    @Autowired
    private RoomRepository roomRepo;

    @Autowired
    private renterRepository renterRepo;

    @Autowired
    private vehicleRepository vehicleRepo;

    @Autowired
    private RoomSequenceService roomSequenceService;

    @GetMapping
    @Cacheable("rooms")
    public List<RoomSummaryDto> getAllRooms() {
        return roomRepo.findAllRoomSummaries();
    }

    @PostMapping
    @CacheEvict(value = {"rooms", "utilityBoard", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity<?> createRoom(@RequestBody room newRoom) {
        if (newRoom.getRoomNumber() == null || newRoom.getRoomNumber().isBlank()) {
            return ResponseEntity.badRequest().body("Số phòng không được để trống.");
        }
        if (roomRepo.existsById(newRoom.getRoomNumber())) {
            return ResponseEntity.badRequest().body("Phòng đã tồn tại!");
        }
        if (newRoom.getCurrentRenters() == null) newRoom.setCurrentRenters(0);
        if (newRoom.getCurrentVehicles() == null) newRoom.setCurrentVehicles(0);
        if (newRoom.getRenterSeqCounter() == null) newRoom.setRenterSeqCounter(0);
        if (newRoom.getVehicleSeqCounter() == null) newRoom.setVehicleSeqCounter(0);

        return ResponseEntity.ok(roomRepo.save(newRoom));
    }

    @DeleteMapping("/{roomNumber}")
    @Transactional
    @CacheEvict(value = {"rooms", "utilityBoard", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity<?> deleteRoom(@PathVariable String roomNumber) {
        room r = roomRepo.findById(roomNumber).orElse(null);
        if (r == null) {
            return ResponseEntity.notFound().build();
        }
        roomRepo.delete(r);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{roomNumber}")
    @Transactional
    @CacheEvict(value = {"rooms", "utilityBoard", "paymentRoomStatus"}, allEntries = true)
    public ResponseEntity<room> updateRoom(
            @PathVariable String roomNumber,
            @RequestBody room updatedRoom) {

        room existing = roomRepo.findById(roomNumber).orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        roomStatus oldStatus = existing.getStatus();
        roomStatus newStatus = updatedRoom.getStatus();

        existing.setArea(updatedRoom.getArea());
        existing.setPrice(updatedRoom.getPrice());
        existing.setStatus(newStatus);

        if (oldStatus == roomStatus.OCCUPIED && newStatus == roomStatus.AVAILABLE) {
            List<renter> renters = renterRepo.findByRoomRoomNumber(roomNumber);
            for (renter r : renters) {
                roomSequenceService.releaseRenterIdAndDecrement(r.getId(), roomNumber);
            }
            renterRepo.deleteAll(renters);
        }

        return ResponseEntity.ok(roomRepo.save(existing));
    }

    @GetMapping("/{roomNumber}/details")
    public ResponseEntity<?> getRoomDetails(@PathVariable String roomNumber) {
        room target = roomRepo.findById(roomNumber).orElse(null);
        if (target == null) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> details = new HashMap<>();
        details.put("roomNumber", target.getRoomNumber());
        details.put("area", target.getArea());
        details.put("price", target.getPrice());
        details.put("status", target.getStatus());
        details.put("currentRenters", target.getCurrentRenters());
        details.put("currentVehicles", target.getCurrentVehicles());

        var renterList = new ArrayList<>();
        for (renter r : renterRepo.findByRoomRoomNumber(roomNumber)) {
            var rMap = new HashMap<String, Object>();
            rMap.put("fullName", r.getFullName());
            rMap.put("cccd", r.getCccdNumber());
            rMap.put("phone", r.getPhone() != null ? r.getPhone() : "-");
            rMap.put("dob", r.getDob() != null ? r.getDob().toString() : "-");
            renterList.add(rMap);
        }
        details.put("renters", renterList);

        var vehicleList = new ArrayList<>();
        for (vehicle v : vehicleRepo.findByRoomRoomNumber(roomNumber)) {
            var vMap = new HashMap<String, Object>();
            vMap.put("plateNumber", v.getPlateNumber());
            vMap.put("vehicleType", v.getVehicleType() != null ? v.getVehicleType() : "-");
            vehicleList.add(vMap);
        }
        details.put("vehicles", vehicleList);

        return ResponseEntity.ok(details);
    }
}