package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportNewClientsFilter(
        LocalDate dateFrom,
        LocalDate dateTo
) {}

