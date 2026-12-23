package com.hung.roomrental.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomSequenceService {

    @PersistenceContext
    private EntityManager em;

    // 1. Thay tháº¿ BEFORE INSERT ON renter
    @Transactional
    public String allocateRenterIdAndIncrement(String roomNumber) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new IllegalArgumentException("Sá»‘ phÃ²ng khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng");
        }
        int nextSeq = getNextRenterSeq(roomNumber);
        em.createNativeQuery("UPDATE Room SET current_renters = COALESCE(current_renters, 0) + 1 WHERE room_number = :room")
                .setParameter("room", roomNumber)
                .executeUpdate();
        return roomNumber + "-" + nextSeq;
    }

    // 2. Thay tháº¿ AFTER DELETE ON renter
    @Transactional
    public void releaseRenterIdAndDecrement(String renterId, String roomNumber) {
        if (roomNumber == null || renterId == null) return;
        int seqNo = extractSeq(renterId);
        if (seqNo > 0) {
            em.createNativeQuery("INSERT IGNORE INTO room_seq_pool (room_number, seq_no) VALUES (:room, :seq)")
                    .setParameter("room", roomNumber)
                    .setParameter("seq", seqNo)
                    .executeUpdate();
        }
        em.createNativeQuery("UPDATE Room SET current_renters = GREATEST(0, COALESCE(current_renters, 0) - 1) WHERE room_number = :room")
                .setParameter("room", roomNumber)
                .executeUpdate();
    }

    // 3. Thay tháº¿ BEFORE UPDATE ON renter (khi Ä‘á»•i phÃ²ng)
    @Transactional
    public String moveRenterRoom(String oldId, String oldRoom, String newRoom) {
        if (java.util.Objects.equals(oldRoom, newRoom)) {
            return oldId;
        }
        if (oldRoom != null) {
            releaseRenterIdAndDecrement(oldId, oldRoom);
        }
        if (newRoom != null) {
            return allocateRenterIdAndIncrement(newRoom);
        }
        return oldId;
    }

    // 4. Thay tháº¿ BEFORE INSERT ON vehicle
    @Transactional
    public String allocateVehicleIdAndIncrement(String roomNumber) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new IllegalArgumentException("Sá»‘ phÃ²ng khÃ´ng Ä‘Æ°á»£c Ä‘á»ƒ trá»‘ng");
        }
        int nextSeq = getNextVehicleSeq(roomNumber);
        em.createNativeQuery("UPDATE Room SET current_vehicles = COALESCE(current_vehicles, 0) + 1 WHERE room_number = :room")
                .setParameter("room", roomNumber)
                .executeUpdate();
        return roomNumber + "-" + nextSeq;
    }

    // 5. Thay tháº¿ AFTER DELETE ON vehicle
    @Transactional
    public void releaseVehicleIdAndDecrement(String vehicleId, String roomNumber) {
        if (roomNumber == null || vehicleId == null) return;
        int seqNo = extractSeq(vehicleId);
        if (seqNo > 0) {
            em.createNativeQuery("INSERT IGNORE INTO room_vehicle_pool (room_number, seq_no) VALUES (:room, :seq)")
                    .setParameter("room", roomNumber)
                    .setParameter("seq", seqNo)
                    .executeUpdate();
        }
        em.createNativeQuery("UPDATE Room SET current_vehicles = GREATEST(0, COALESCE(current_vehicles, 0) - 1) WHERE room_number = :room")
                .setParameter("room", roomNumber)
                .executeUpdate();
    }

    // 6. Thay tháº¿ BEFORE UPDATE ON vehicle (khi Ä‘á»•i phÃ²ng)
    @Transactional
    public String moveVehicleRoom(String oldId, String oldRoom, String newRoom) {
        if (java.util.Objects.equals(oldRoom, newRoom)) {
            return oldId;
        }
        if (oldRoom != null) {
            releaseVehicleIdAndDecrement(oldId, oldRoom);
        }
        if (newRoom != null) {
            return allocateVehicleIdAndIncrement(newRoom);
        }
        return oldId;
    }

    // --- Helper láº¥y sá»‘ thá»© tá»± káº¿ tiáº¿p tá»« pool hoáº·c counter ---
    private int getNextRenterSeq(String roomNumber) {
        List<?> pool = em.createNativeQuery(
                        "SELECT MIN(seq_no) FROM room_seq_pool WHERE room_number = :room FOR UPDATE")
                .setParameter("room", roomNumber)
                .getResultList();

        if (!pool.isEmpty() && pool.get(0) != null) {
            int nextSeq = ((Number) pool.get(0)).intValue();
            em.createNativeQuery("DELETE FROM room_seq_pool WHERE room_number = :room AND seq_no = :seq")
                    .setParameter("room", roomNumber)
                    .setParameter("seq", nextSeq)
                    .executeUpdate();
            return nextSeq;
        }

        Number counter = (Number) em.createNativeQuery(
                        "SELECT COALESCE(renter_seq_counter, 0) + 1 FROM Room WHERE room_number = :room FOR UPDATE")
                .setParameter("room", roomNumber)
                .getSingleResult();
        int nextSeq = counter.intValue();
        em.createNativeQuery("UPDATE Room SET renter_seq_counter = :seq WHERE room_number = :room")
                .setParameter("seq", nextSeq)
                .setParameter("room", roomNumber)
                .executeUpdate();
        return nextSeq;
    }

    private int getNextVehicleSeq(String roomNumber) {
        List<?> pool = em.createNativeQuery(
                        "SELECT MIN(seq_no) FROM room_vehicle_pool WHERE room_number = :room FOR UPDATE")
                .setParameter("room", roomNumber)
                .getResultList();

        if (!pool.isEmpty() && pool.get(0) != null) {
            int nextSeq = ((Number) pool.get(0)).intValue();
            em.createNativeQuery("DELETE FROM room_vehicle_pool WHERE room_number = :room AND seq_no = :seq")
                    .setParameter("room", roomNumber)
                    .setParameter("seq", nextSeq)
                    .executeUpdate();
            return nextSeq;
        }

        Number counter = (Number) em.createNativeQuery(
                        "SELECT COALESCE(vehicle_seq_counter, 0) + 1 FROM Room WHERE room_number = :room FOR UPDATE")
                .setParameter("room", roomNumber)
                .getSingleResult();
        int nextSeq = counter.intValue();
        em.createNativeQuery("UPDATE Room SET vehicle_seq_counter = :seq WHERE room_number = :room")
                .setParameter("seq", nextSeq)
                .setParameter("room", roomNumber)
                .executeUpdate();
        return nextSeq;
    }

    private int extractSeq(String id) {
        int idx = id.lastIndexOf('-');
        if (idx == -1 || idx == id.length() - 1) return -1;
        try {
            return Integer.parseInt(id.substring(idx + 1));
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}