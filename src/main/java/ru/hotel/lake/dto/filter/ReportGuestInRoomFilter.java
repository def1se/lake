package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportGuestInRoomFilter(
        Integer roomId,
        LocalDate onDate
) {}

