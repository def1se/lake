package ru.hotel.lake.dto.filter;

import java.time.LocalDate;

public record ReportRoomVacancyFilter(
        Integer roomId,
        LocalDate fromDate
) {}

