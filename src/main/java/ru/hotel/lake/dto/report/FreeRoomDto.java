package ru.hotel.lake.dto.report;

public record FreeRoomDto(
        Integer roomId, String number, String hotelName, String typeName, Integer capacity
) {}

