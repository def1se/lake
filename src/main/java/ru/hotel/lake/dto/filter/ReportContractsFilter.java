package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportContractsFilter(
        LocalDate dateFrom,
        LocalDate dateTo
) {}

