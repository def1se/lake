package ru.hotel.lake.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(name = "amount", nullable = false)
    private Double amount;

    @Column(name = "type", nullable = false, length = 20)
    private String type;

    public String getBookingInfo() {
        return booking != null ? "Бронь #" + booking.getId() : null;
    }
}