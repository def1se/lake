package ru.hotel.lake.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PersonHistoryDto(
        String hotelName, String roomNumber, LocalDate checkIn, LocalDate checkOut,
        BigDecimal roomPrice, BigDecimal servicesPrice, BigDecimal totalPaid
) {}

