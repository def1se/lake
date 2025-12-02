package ru.hotel.lake.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "statistics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Statistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(name = "period", nullable = false)
    private LocalDate period;

    @Column(name = "bookings_count")
    @Builder.Default
    private Integer bookingsCount = 0;

    @Column(name = "revenue")
    @Builder.Default
    private Double revenue = 0.0;

    public String getRoomInfo() {
        return room != null ? room.getNumber() + " (" + room.getHotelName() + ")" : null;
    }
}