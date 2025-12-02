package ru.hotel.lake.dto.report;

import java.time.LocalDate;

public record OccupiedFreeByDateDto(
        String number, String hotelName, String typeName,
        LocalDate checkOut, String guestName
) {}

