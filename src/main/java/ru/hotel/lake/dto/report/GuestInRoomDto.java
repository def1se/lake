package ru.hotel.lake.dto.report;

import java.math.BigDecimal;

public record GuestInRoomDto(
    String guestName, String phone,
    BigDecimal servicesTotal, String servicesUsed,
    String complaints
) {}

