package ru.hotel.lake.dto.report;

import java.time.LocalDate;

public record GuestByCharsDto(
        String firstName, String lastName, String phone,
        String hotelName, String roomType, LocalDate checkIn, LocalDate checkOut
) {}

