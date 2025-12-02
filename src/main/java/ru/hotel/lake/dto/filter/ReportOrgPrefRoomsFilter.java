package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportOrgPrefRoomsFilter(
        Integer organizationId,
        LocalDate dateFrom,
        LocalDate dateTo
) {}

