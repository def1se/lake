package ru.hotel.lake.dto.report;

import java.math.BigDecimal;

public record ProfitabilityDto(
        String typeName, Integer capacity,
        Long bookings, BigDecimal revenue, BigDecimal profit
) {}

