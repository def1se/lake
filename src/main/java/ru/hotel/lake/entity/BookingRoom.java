package ru.hotel.lake.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "booking_rooms")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(name = "price", nullable = false)
    private Double price;

    public String getBookingInfo() {
        return booking != null ? "Бронь #" + booking.getId() : null;
    }

    public String getRoomInfo() {
        return room != null ? room.getNumber() + " (" + room.getRoomTypeName() + ")" : null;
    }
}