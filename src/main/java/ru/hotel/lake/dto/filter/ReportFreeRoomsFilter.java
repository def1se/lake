package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportFreeRoomsFilter(
        LocalDate onDate,
        Integer hotelId,
        Integer roomTypeId,
        Integer minCapacity
) {}

