package ru.hotel.lake.dto.report;

import java.time.LocalDate;

public record DissatisfiedDto(
        String guestName, Integer rating, String comment, LocalDate checkOut
) {}

