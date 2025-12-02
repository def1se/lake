package ru.hotel.lake.dto.report;

import java.math.BigDecimal;

public record PartnersShareDto(
        Long partnerBookings, Long totalBookings, BigDecimal percent
) {}

