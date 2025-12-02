package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportProfitabilityFilter(
        LocalDate dateFrom,
        LocalDate dateTo,
        Integer roomTypeId,
        Integer minCapacity,
        Double overheadPercent
) {}

