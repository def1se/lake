package ru.hotel.lake.dto.report;

import java.time.LocalDate;

public record NewClientDto(
        String guestName, String phone, LocalDate firstCheckIn
) {}

