package ru.hotel.lake.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractDto(
        String orgName, String type, LocalDate start, LocalDate end, BigDecimal discount
) {}

