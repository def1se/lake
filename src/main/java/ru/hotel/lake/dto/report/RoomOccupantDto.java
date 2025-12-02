package ru.hotel.lake.dto.report;

import java.time.LocalDate;

public record RoomOccupantDto(
        String guestName, LocalDate checkIn, LocalDate checkOut
) {}

