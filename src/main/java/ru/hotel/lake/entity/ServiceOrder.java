package ru.hotel.lake.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "service_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id")
    private Service service;

    @Column(name = "price", nullable = false)
    private Double price;

    public String getBookingInfo() {
        return booking != null ? "Бронь #" + booking.getId() : null;
    }

    public String getServiceName() {
        return service != null ? service.getName() : null;
    }
}