package ru.hotel.lake.dto.report;

import java.math.BigDecimal;

public record FrequentGuestDto(
        String guestName, Long visits, BigDecimal totalSpent
) {}

