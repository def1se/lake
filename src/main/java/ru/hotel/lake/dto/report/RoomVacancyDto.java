package ru.hotel.lake.dto.report;

import java.time.LocalDate;

public record RoomVacancyDto(
        String number, String hotelName, String typeName,
        LocalDate freeFrom, LocalDate freeTo
) {}

