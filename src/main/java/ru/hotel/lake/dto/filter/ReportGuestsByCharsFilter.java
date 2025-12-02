package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportGuestsByCharsFilter(
        LocalDate dateFrom,
        LocalDate dateTo,
        Integer hotelId,
        Integer roomTypeId,
        Integer minCapacity
) {}

