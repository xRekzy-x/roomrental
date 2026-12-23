package com.hung.roomrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "room")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {

    @Id
    @Column(name = "room_number", nullable = false, unique = true, length = 20)
    private String roomNumber;

    @Column(name = "area")
    private Double area;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "current_renters")
    private Integer currentRenters;

    @Column(name = "current_vehicles")
    private Integer currentVehicles;

    @Column(name = "renter_seq_counter")
    private Integer renterSeqCounter;

    @Column(name = "vehicle_seq_counter")
    private Integer vehicleSeqCounter;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private RoomStatus status;

    @OneToMany(mappedBy = "room")
    @JsonIgnore //Ngáº¯t hoÃ n toÃ n vÃ²ng láº·p tá»« room sang renter - trÃ¡nh láº·p láº¡i vÃ´ háº¡n
    private List<Renter> renters = new ArrayList<>();

    @OneToOne(mappedBy = "room")
    @JsonIgnore
    private Account account;
}