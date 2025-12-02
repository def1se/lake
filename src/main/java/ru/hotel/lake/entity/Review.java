package ru.hotel.lake.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "comment", nullable = false)
    private String comment;

    public String getBookingInfo() {
        return booking != null ? "Бронь #" + booking.getId() : null;
    }

    public String getGuestName() {
        return booking != null && booking.getGuest() != null ? booking.getGuest().getFullName() : null;
    }
}