package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportOrgVolumeFilter(
        Integer minRooms,
        LocalDate dateFrom,
        LocalDate dateTo
) {}

