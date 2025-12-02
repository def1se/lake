package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportRoomOccupantsFilter(
        Integer roomId,
        LocalDate dateFrom,
        LocalDate dateTo
) {}

