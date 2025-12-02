package ru.hotel.lake.dto.report;

import java.math.BigDecimal;

public record OrgPrefRoomsDto(
        String typeName, Integer capacity, Long bookingsCount, BigDecimal totalRevenue
) {}

