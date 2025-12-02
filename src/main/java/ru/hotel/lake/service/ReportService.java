package ru.hotel.lake.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.hotel.lake.dto.filter.*;
import ru.hotel.lake.dto.report.*;
import ru.hotel.lake.repository.ReportRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;

    // 1. Фирмы по объему
    public List<OrgVolumeDto> getOrganizationsByBookedVolume(ReportOrgVolumeFilter f) {
        if (f.minRooms() == null) {
            return Collections.emptyList();
        }
        try {
            return reportRepository.findOrganizationsByVolume(
                            f.minRooms(),
                            f.dateFrom(),
                            f.dateTo()
                    ).stream()
                    .map(row -> {
                        String name = (String) row[0];
                        Long count = row[1] instanceof Number 
                                ? ((Number) row[1]).longValue() 
                                : Long.parseLong(row[1].toString());
                        return new OrgVolumeDto(name, count);
                    })
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при получении данных: " + e.getMessage(), e);
        }
    }

    // 2. Постояльцы по характеристикам
    public List<GuestByCharsDto> getGuestsByRoomCharacteristics(ReportGuestsByCharsFilter f) {
        if (f.dateFrom() == null || f.dateTo() == null) {
            return Collections.emptyList();
        }
        Integer hotelId = f.hotelId() != null ? f.hotelId() : -1;
        Integer roomTypeId = f.roomTypeId() != null ? f.roomTypeId() : -1;
        Integer minCapacity = f.minCapacity() != null ? f.minCapacity() : 0;
        return reportRepository.findGuestsByRoomCharacteristics(
                        f.dateFrom(), f.dateTo(),
                        hotelId, roomTypeId, minCapacity
                ).stream()
                .map(row -> {
                    LocalDate checkIn = convertToLocalDate(row[5]);
                    LocalDate checkOut = convertToLocalDate(row[6]);
                    return new GuestByCharsDto(
                            (String) row[0], (String) row[1], (String) row[2],
                            (String) row[3], (String) row[4],
                            checkIn, checkOut
                    );
                })
                .toList();
    }
    
    private LocalDate convertToLocalDate(Object dateObj) {
        if (dateObj == null) return null;
        if (dateObj instanceof LocalDate) return (LocalDate) dateObj;
        if (dateObj instanceof java.sql.Date) {
            return ((java.sql.Date) dateObj).toLocalDate();
        }
        if (dateObj instanceof java.util.Date) {
            return new java.sql.Date(((java.util.Date) dateObj).getTime()).toLocalDate();
        }
        return LocalDate.parse(dateObj.toString());
    }

    // 3. Свободные сейчас
    public List<FreeRoomDto> getFreeRoomsNow() {
        try {
            return reportRepository.findFreeRoomsNow().stream()
                    .map(row -> new FreeRoomDto(
                            (Integer) row[0], (String) row[1], (String) row[2],
                            (String) row[3], (Integer) row[4]
                    ))
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при получении свободных номеров: " + e.getMessage(), e);
        }
    }

    // 4. Свободные на дату
    public List<FreeRoomDto> getFreeRoomsByCharacteristics(ReportFreeRoomsFilter f) {
        if (f.onDate() == null) {
            return Collections.emptyList();
        }
        try {
            Integer hotelId = f.hotelId() != null ? f.hotelId() : -1;
            Integer roomTypeId = f.roomTypeId() != null ? f.roomTypeId() : -1;
            Integer minCapacity = f.minCapacity() != null ? f.minCapacity() : 0;
            return reportRepository.findFreeRoomsOnDate(
                            f.onDate(), hotelId, roomTypeId, minCapacity
                    ).stream()
                    .map(row -> new FreeRoomDto(
                            (Integer) row[0], (String) row[1], (String) row[2],
                            (String) row[3], (Integer) row[4]
                    ))
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при получении свободных номеров на дату: " + e.getMessage(), e);
        }
    }

    // 5. Окно простоя
    public RoomVacancyDto getRoomVacancy(ReportRoomVacancyFilter f) {
        if (f.roomId() == null) {
            return null;
        }
        try {
            LocalDate fromDate = f.fromDate() != null ? f.fromDate() : LocalDate.now();
            System.out.println("Calling findRoomVacancy with roomId=" + f.roomId() + ", fromDate=" + fromDate);
            List<Object[]> results = reportRepository.findRoomVacancy(f.roomId(), fromDate);
            System.out.println("Query result: list size=" + (results != null ? results.size() : "null"));
            if (results == null || results.isEmpty()) {
                System.err.println("Query returned null or empty list");
                return null;
            }
            Object[] row = results.get(0);
            System.out.println("Row length: " + row.length);
            for (int i = 0; i < row.length; i++) {
                System.out.println("  row[" + i + "] = " + row[i] + " (type: " + (row[i] != null ? row[i].getClass().getName() : "null") + ")");
            }
            if (row.length < 5) {
                System.err.println("Query returned insufficient data. Row length: " + row.length);
                return null;
            }
            // Проверяем, что все необходимые поля не null
            if (row[0] == null || row[1] == null || row[2] == null) {
                System.err.println("Some required fields are null");
                return null;
            }
            LocalDate freeFrom = convertToLocalDate(row[3]);
            LocalDate freeTo = convertToLocalDate(row[4]);
            if (freeFrom == null || freeTo == null) {
                System.err.println("Date conversion failed. freeFrom: " + freeFrom + ", freeTo: " + freeTo);
                return null;
            }
            return new RoomVacancyDto(
                    (String) row[0], (String) row[1], (String) row[2],
                    freeFrom, freeTo
            );
        } catch (Exception e) {
            System.err.println("Error in getRoomVacancy: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Ошибка при получении окна простоя: " + e.getMessage(), e);
        }
    }

    // 6. Освобождающиеся
    public List<OccupiedFreeByDateDto> getOccupiedRoomsFreeByDate(ReportRoomsFreeByDateFilter f) {
        return reportRepository.findOccupiedRoomsFreeByDate(f.freeByDate()).stream()
                .map(row -> new OccupiedFreeByDateDto(
                        (String) row[0], (String) row[1], (String) row[2],
                        convertToLocalDate(row[3]), (String) row[4]
                ))
                .toList();
    }

    // 7. Предпочтения фирмы
    public List<OrgPrefRoomsDto> getOrganizationPreferredRooms(ReportOrgPrefRoomsFilter f) {
        if (f.organizationId() == null) {
            return Collections.emptyList();
        }
        LocalDate dateFrom = f.dateFrom() != null ? f.dateFrom() : LocalDate.of(2000, 1, 1);
        LocalDate dateTo = f.dateTo() != null ? f.dateTo() : LocalDate.of(2099, 12, 31);
        return reportRepository.findOrgPreferredRooms(
                        f.organizationId(), dateFrom, dateTo
                ).stream()
                .map(row -> {
                    Long count = row[2] instanceof Number 
                            ? ((Number) row[2]).longValue() 
                            : Long.parseLong(row[2].toString());
                    BigDecimal revenue = row[3] instanceof BigDecimal 
                            ? (BigDecimal) row[3] 
                            : row[3] instanceof Number 
                                ? BigDecimal.valueOf(((Number) row[3]).doubleValue())
                                : BigDecimal.ZERO;
                    return new OrgPrefRoomsDto(
                            (String) row[0], (Integer) row[1], count, revenue
                    );
                })
                .toList();
    }

    // 8. Недовольные
    public List<DissatisfiedDto> getDissatisfiedClients(ReportDissatisfiedFilter f) {
        int maxRating = f.minRating() != null ? f.minRating() : 3;
        return reportRepository.findDissatisfied(maxRating).stream()
                .map(row -> new DissatisfiedDto(
                        (String) row[0], (Integer) row[1], (String) row[2], convertToLocalDate(row[3])
                ))
                .toList();
    }

    // 9. Рентабельность
    public List<ProfitabilityDto> getProfitability(ReportProfitabilityFilter f) {
        BigDecimal overhead = f.overheadPercent() != null
                ? BigDecimal.valueOf(f.overheadPercent())
                : BigDecimal.ZERO;
        LocalDate dateFrom = f.dateFrom() != null ? f.dateFrom() : LocalDate.of(1900, 1, 1);
        LocalDate dateTo = f.dateTo() != null ? f.dateTo() : LocalDate.of(2099, 12, 31);
        Integer roomTypeId = f.roomTypeId() != null ? f.roomTypeId() : -1;
        Integer minCapacity = f.minCapacity() != null ? f.minCapacity() : 0;

        return reportRepository.findProfitability(
                        dateFrom, dateTo,
                        roomTypeId, minCapacity, overhead
                ).stream()
                .map(row -> {
                    Long bookings = row[2] instanceof Number 
                            ? ((Number) row[2]).longValue() 
                            : Long.parseLong(row[2].toString());
                    BigDecimal revenue = row[3] instanceof BigDecimal 
                            ? (BigDecimal) row[3] 
                            : row[3] instanceof Number 
                                ? BigDecimal.valueOf(((Number) row[3]).doubleValue())
                                : BigDecimal.ZERO;
                    BigDecimal profit = row[4] instanceof BigDecimal 
                            ? (BigDecimal) row[4] 
                            : row[4] instanceof Number 
                                ? BigDecimal.valueOf(((Number) row[4]).doubleValue())
                                : BigDecimal.ZERO;
                    return new ProfitabilityDto(
                            (String) row[0], (Integer) row[1], bookings, revenue, profit
                    );
                })
                .toList();
    }

    // 10. Гость в номере
    public GuestInRoomDto getGuestInRoom(ReportGuestInRoomFilter f) {
        if (f.roomId() == null || f.onDate() == null) {
            return null;
        }
        try {
            System.out.println("Calling findGuestInRoom with roomId=" + f.roomId() + ", onDate=" + f.onDate());
            List<Object[]> results = reportRepository.findGuestInRoom(f.roomId(), f.onDate());
            System.out.println("Query result: list size=" + (results != null ? results.size() : "null"));
            if (results == null || results.isEmpty()) {
                System.out.println("No guest found in room " + f.roomId() + " on date " + f.onDate());
                return null;
            }
            Object[] row = results.get(0);
            System.out.println("Row length: " + row.length);
            for (int i = 0; i < row.length; i++) {
                System.out.println("  row[" + i + "] = " + row[i] + " (type: " + (row[i] != null ? row[i].getClass().getName() : "null") + ")");
            }
            if (row.length < 5) {
                System.err.println("Query returned insufficient data. Row length: " + row.length);
                return null;
            }
            BigDecimal servicesTotal = row[2] instanceof BigDecimal 
                    ? (BigDecimal) row[2] 
                    : row[2] instanceof Number 
                        ? BigDecimal.valueOf(((Number) row[2]).doubleValue())
                        : BigDecimal.ZERO;
            String servicesUsed = row[3] != null && !((String) row[3]).isEmpty() ? (String) row[3] : "Нет";
            String complaints = row[4] != null && !((String) row[4]).isEmpty() ? (String) row[4] : "Нет жалоб";
            return new GuestInRoomDto(
                    (String) row[0], (String) row[1], servicesTotal, servicesUsed, complaints
            );
        } catch (Exception e) {
            System.err.println("Error in getGuestInRoom: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // 11. Договоры
    public List<ContractDto> getContractsByPeriod(ReportContractsFilter f) {
        LocalDate dateFrom = f.dateFrom() != null ? f.dateFrom() : LocalDate.of(2000, 1, 1);
        LocalDate dateTo = f.dateTo() != null ? f.dateTo() : LocalDate.of(2099, 12, 31);
        System.out.println("getContractsByPeriod - dateFrom: " + dateFrom + ", dateTo: " + dateTo);
        try {
            List<Object[]> results = reportRepository.findContracts(dateFrom, dateTo);
            if (results == null) {
                return Collections.emptyList();
            }
            System.out.println("Query returned " + results.size() + " contracts");
            return results.stream()
                    .map(row -> {
                        BigDecimal discount = row[4] instanceof BigDecimal 
                                ? (BigDecimal) row[4] 
                                : row[4] instanceof Number 
                                    ? BigDecimal.valueOf(((Number) row[4]).doubleValue())
                                    : BigDecimal.ZERO;
                        return new ContractDto(
                                (String) row[0], (String) row[1],
                                convertToLocalDate(row[2]), convertToLocalDate(row[3]), discount
                        );
                    })
                    .toList();
        } catch (Exception e) {
            System.err.println("Error in getContractsByPeriod: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // 12. Топ гостей
    public List<FrequentGuestDto> getFrequentGuests(ReportFrequentGuestsFilter f) {
        Integer top = f.top() != null && f.top() > 0 ? f.top() : 10;
        Integer hotelId = f.hotelId() != null ? f.hotelId() : -1;
        return reportRepository.findFrequentGuests(hotelId, top).stream()
                .map(row -> {
                    Long visits = row[1] instanceof Number 
                            ? ((Number) row[1]).longValue() 
                            : Long.parseLong(row[1].toString());
                    BigDecimal totalSpent = row[2] instanceof BigDecimal 
                            ? (BigDecimal) row[2] 
                            : row[2] instanceof Number 
                                ? BigDecimal.valueOf(((Number) row[2]).doubleValue())
                                : BigDecimal.ZERO;
                    return new FrequentGuestDto((String) row[0], visits, totalSpent);
                })
                .toList();
    }

    // 13. Новые клиенты
    public List<NewClientDto> getNewClients(ReportNewClientsFilter f) {
        if (f.dateFrom() == null || f.dateTo() == null) {
            return Collections.emptyList();
        }
        return reportRepository.findNewClients(f.dateFrom(), f.dateTo()).stream()
                .map(row -> new NewClientDto((String) row[0], (String) row[1], convertToLocalDate(row[2])))
                .toList();
    }

    // 14. История
    public List<PersonHistoryDto> getPersonHistory(ReportPersonHistoryFilter f) {
        return reportRepository.findPersonHistory(f.firstName(), f.lastName()).stream()
                .map(row -> {
                    BigDecimal roomPrice = row[4] instanceof BigDecimal 
                            ? (BigDecimal) row[4] 
                            : row[4] instanceof Number 
                                ? BigDecimal.valueOf(((Number) row[4]).doubleValue())
                                : BigDecimal.ZERO;
                    BigDecimal servicesPrice = row[5] instanceof BigDecimal 
                            ? (BigDecimal) row[5] 
                            : row[5] instanceof Number 
                                ? BigDecimal.valueOf(((Number) row[5]).doubleValue())
                                : BigDecimal.ZERO;
                    BigDecimal totalPaid = row[6] instanceof BigDecimal 
                            ? (BigDecimal) row[6] 
                            : row[6] instanceof Number 
                                ? BigDecimal.valueOf(((Number) row[6]).doubleValue())
                                : BigDecimal.ZERO;
                    return new PersonHistoryDto(
                            (String) row[0], (String) row[1],
                            convertToLocalDate(row[2]), convertToLocalDate(row[3]),
                            roomPrice, servicesPrice, totalPaid
                    );
                })
                .toList();
    }

    // 15. Кто занимал
    public List<RoomOccupantDto> getRoomOccupants(ReportRoomOccupantsFilter f) {
        LocalDate dateFrom = f.dateFrom() != null ? f.dateFrom() : LocalDate.of(1900, 1, 1);
        LocalDate dateTo = f.dateTo() != null ? f.dateTo() : LocalDate.of(2099, 12, 31);
        return reportRepository.findRoomOccupants(f.roomId(), dateFrom, dateTo).stream()
                .map(row -> new RoomOccupantDto((String) row[0], convertToLocalDate(row[1]), convertToLocalDate(row[2])))
                .toList();
    }

    // 16. Доля партнёров
    public PartnersShareDto getPartnersShare(ReportPartnersShareFilter f) {
        try {
            List<Object[]> results = reportRepository.findPartnersShare();
            System.out.println("Partners share query result: list size=" + (results != null ? results.size() : "null"));
            if (results == null || results.isEmpty()) {
                System.err.println("Query returned null or empty list");
                return new PartnersShareDto(0L, 0L, BigDecimal.ZERO);
            }
            Object[] row = results.get(0);
            System.out.println("Row length: " + row.length);
            for (int i = 0; i < row.length; i++) {
                System.out.println("  row[" + i + "] = " + row[i] + " (type: " + (row[i] != null ? row[i].getClass().getName() : "null") + ")");
            }
            if (row.length < 3) {
                System.err.println("Query returned insufficient data. Row length: " + row.length);
                return new PartnersShareDto(0L, 0L, BigDecimal.ZERO);
            }
            Long partnerCount = row[0] instanceof Number 
                    ? ((Number) row[0]).longValue() 
                    : row[0] != null ? Long.parseLong(row[0].toString()) : 0L;
            Long totalCount = row[1] instanceof Number 
                    ? ((Number) row[1]).longValue() 
                    : row[1] != null ? Long.parseLong(row[1].toString()) : 0L;
            BigDecimal percentage = row[2] instanceof BigDecimal 
                    ? (BigDecimal) row[2] 
                    : row[2] instanceof Number 
                        ? BigDecimal.valueOf(((Number) row[2]).doubleValue())
                        : BigDecimal.ZERO;
            return new PartnersShareDto(partnerCount, totalCount, percentage);
        } catch (Exception e) {
            System.err.println("Error in getPartnersShare: " + e.getMessage());
            e.printStackTrace();
            return new PartnersShareDto(0L, 0L, BigDecimal.ZERO);
        }
    }
}

