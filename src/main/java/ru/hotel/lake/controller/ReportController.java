package ru.hotel.lake.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.hotel.lake.dto.filter.*;
import ru.hotel.lake.repository.*;
import ru.hotel.lake.service.ReportService;

import java.time.LocalDate;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final OrganizationRepository organizationRepository;
    private final HotelBuildingRepository hotelBuildingRepository;
    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;

    @GetMapping
    public String reportsHome() {
        return "reports/index";
    }

    // 1. Фирмы по объёму
    @GetMapping("/org-volume")
    public String orgVolumeForm(
            @RequestParam(required = false) Integer minRooms,
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            Model model) {
        try {
            ReportOrgVolumeFilter filter = new ReportOrgVolumeFilter(minRooms, dateFrom, dateTo);
            var orgs = reportService.getOrganizationsByBookedVolume(filter);
            model.addAttribute("orgs", orgs != null ? orgs : java.util.Collections.emptyList());
            model.addAttribute("totalCount", orgs != null ? orgs.size() : 0);
        } catch (Exception e) {
            model.addAttribute("orgs", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/org-volume";
    }

    // 2. Постояльцы по характеристикам
    @GetMapping("/guests-by-chars")
    public String guestsByChars(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Integer hotelId,
            @RequestParam(required = false) Integer roomTypeId,
            @RequestParam(required = false) Integer minCapacity,
            Model model) {
        model.addAttribute("hotels", hotelBuildingRepository.findAllByOrderByName());
        model.addAttribute("roomTypes", roomTypeRepository.findAllByOrderByName());
        try {
            ReportGuestsByCharsFilter filter = new ReportGuestsByCharsFilter(
                    dateFrom, dateTo, hotelId, roomTypeId, minCapacity
            );
            var guests = reportService.getGuestsByRoomCharacteristics(filter);
            model.addAttribute("guests", guests != null ? guests : java.util.Collections.emptyList());
            model.addAttribute("totalCount", guests != null ? guests.size() : 0);
        } catch (Exception e) {
            model.addAttribute("guests", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/guests-by-chars";
    }

    // 3 + 4. Свободные номера (сейчас + на дату)
    @GetMapping("/free-rooms")
    public String freeRooms(
            @RequestParam(required = false) LocalDate onDate,
            @RequestParam(required = false) Integer hotelId,
            @RequestParam(required = false) Integer roomTypeId,
            @RequestParam(required = false) Integer minCapacity,
            Model model) {
        model.addAttribute("hotels", hotelBuildingRepository.findAllByOrderByName());
        model.addAttribute("roomTypes", roomTypeRepository.findAllByOrderByName());
        try {
            var freeNow = reportService.getFreeRoomsNow();
            model.addAttribute("freeNow", freeNow != null ? freeNow : java.util.Collections.emptyList());
            model.addAttribute("freeCountNow", freeNow != null ? freeNow.size() : 0);
            if (onDate != null) {
                ReportFreeRoomsFilter dateFilter = new ReportFreeRoomsFilter(onDate, hotelId, roomTypeId, minCapacity);
                var freeOnDate = reportService.getFreeRoomsByCharacteristics(dateFilter);
                model.addAttribute("freeOnDate", freeOnDate != null ? freeOnDate : java.util.Collections.emptyList());
                model.addAttribute("freeOnDateCount", freeOnDate != null ? freeOnDate.size() : 0);
            }
        } catch (Exception e) {
            model.addAttribute("freeNow", java.util.Collections.emptyList());
            model.addAttribute("freeCountNow", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/free-rooms";
    }

    // 5. Окно простоя номера
    @GetMapping("/room-vacancy")
    public String roomVacancy(
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) LocalDate fromDate,
            Model model) {
        var allRooms = roomRepository.findAllWithAssociations();
        model.addAttribute("rooms", allRooms);
        
        // Отладочная информация
        if (roomId != null) {
            boolean roomExists = allRooms.stream().anyMatch(r -> r.getId().equals(roomId));
            if (!roomExists) {
                model.addAttribute("error", "Номер с ID " + roomId + " не найден в базе данных.");
                return "reports/room-vacancy";
            }
        }
        
        if (roomId != null) {
            try {
                ReportRoomVacancyFilter filter = new ReportRoomVacancyFilter(roomId, fromDate);
                var vacancy = reportService.getRoomVacancy(filter);
                if (vacancy != null) {
                    model.addAttribute("vacancy", vacancy);
                } else {
                    model.addAttribute("error", "Не удалось определить окно простоя для выбранного номера. Запрос выполнен, но результат пуст.");
                }
            } catch (Exception e) {
                model.addAttribute("error", "Ошибка при получении данных: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return "reports/room-vacancy";
    }

    // 6. Освобождающиеся к дате
    @GetMapping("/rooms-free-by-date")
    public String roomsFreeByDate(
            @RequestParam(required = false) LocalDate freeByDate,
            Model model) {
        try {
            if (freeByDate != null) {
                ReportRoomsFreeByDateFilter filter = new ReportRoomsFreeByDateFilter(freeByDate);
                var rooms = reportService.getOccupiedRoomsFreeByDate(filter);
                model.addAttribute("rooms", rooms != null ? rooms : java.util.Collections.emptyList());
                model.addAttribute("totalCount", rooms != null ? rooms.size() : 0);
            }
        } catch (Exception e) {
            model.addAttribute("rooms", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/rooms-free-by-date";
    }

    // 7. Предпочтения организации
    @GetMapping("/org-preferences")
    public String orgPreferences(
            @RequestParam(required = false) Integer organizationId,
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            Model model) {
        model.addAttribute("organizations", organizationRepository.findAllByOrderByName());
        try {
            if (organizationId != null) {
                ReportOrgPrefRoomsFilter filter = new ReportOrgPrefRoomsFilter(organizationId, dateFrom, dateTo);
                var preferences = reportService.getOrganizationPreferredRooms(filter);
                model.addAttribute("preferences", preferences != null ? preferences : java.util.Collections.emptyList());
                model.addAttribute("totalCount", preferences != null ? preferences.size() : 0);
            }
        } catch (Exception e) {
            model.addAttribute("preferences", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/org-preferences";
    }

    // 8. Недовольные клиенты
    @GetMapping("/dissatisfied")
    public String dissatisfied(
            @RequestParam(required = false) Integer minRating,
            Model model) {
        try {
            ReportDissatisfiedFilter filter = new ReportDissatisfiedFilter(minRating);
            var clients = reportService.getDissatisfiedClients(filter);
            model.addAttribute("clients", clients != null ? clients : java.util.Collections.emptyList());
            model.addAttribute("totalCount", clients != null ? clients.size() : 0);
        } catch (Exception e) {
            model.addAttribute("clients", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/dissatisfied";
    }

    // 9. Рентабельность
    @GetMapping("/profitability")
    public String profitability(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            @RequestParam(required = false) Integer roomTypeId,
            @RequestParam(required = false) Integer minCapacity,
            @RequestParam(required = false) Double overheadPercent,
            Model model) {
        model.addAttribute("roomTypes", roomTypeRepository.findAllByOrderByName());
        try {
            ReportProfitabilityFilter filter = new ReportProfitabilityFilter(dateFrom, dateTo, roomTypeId, minCapacity, overheadPercent);
            var types = reportService.getProfitability(filter);
            model.addAttribute("types", types != null ? types : java.util.Collections.emptyList());
            model.addAttribute("totalCount", types != null ? types.size() : 0);
        } catch (Exception e) {
            model.addAttribute("types", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/profitability";
    }

    // 10. Кто сейчас в номере
    @GetMapping("/guest-in-room")
    public String guestInRoom(
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) LocalDate onDate,
            Model model) {
        model.addAttribute("rooms", roomRepository.findAllWithAssociations());
        model.addAttribute("today", LocalDate.now());
        try {
            if (roomId != null && onDate != null) {
                ReportGuestInRoomFilter filter = new ReportGuestInRoomFilter(roomId, onDate);
                model.addAttribute("guest", reportService.getGuestInRoom(filter));
            }
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/guest-in-room";
    }

    // 11. Действующие договоры
    @GetMapping("/contracts")
    public String contracts(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            Model model) {
        try {
            System.out.println("Contracts query - dateFrom: " + dateFrom + ", dateTo: " + dateTo);
            ReportContractsFilter filter = new ReportContractsFilter(dateFrom, dateTo);
            var contracts = reportService.getContractsByPeriod(filter);
            System.out.println("Contracts found: " + (contracts != null ? contracts.size() : 0));
            model.addAttribute("contracts", contracts != null ? contracts : java.util.Collections.emptyList());
            model.addAttribute("totalCount", contracts != null ? contracts.size() : 0);
            // Сохраняем параметры для отображения в форме
            model.addAttribute("dateFrom", dateFrom);
            model.addAttribute("dateTo", dateTo);
        } catch (Exception e) {
            System.err.println("Error in contracts: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("contracts", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/contracts";
    }

    // 12. Часто посещающие
    @GetMapping("/frequent-guests")
    public String frequentGuests(
            @RequestParam(required = false) Integer hotelId,
            @RequestParam(required = false) Integer top,
            Model model) {
        model.addAttribute("hotels", hotelBuildingRepository.findAllByOrderByName());
        try {
            ReportFrequentGuestsFilter filter = new ReportFrequentGuestsFilter(hotelId, top);
            var guests = reportService.getFrequentGuests(filter);
            model.addAttribute("guests", guests != null ? guests : java.util.Collections.emptyList());
            model.addAttribute("totalCount", guests != null ? guests.size() : 0);
        } catch (Exception e) {
            model.addAttribute("guests", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/frequent-guests";
    }

    // 13. Новые клиенты
    @GetMapping("/new-clients")
    public String newClients(
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            Model model) {
        try {
            ReportNewClientsFilter filter = new ReportNewClientsFilter(dateFrom, dateTo);
            var clients = reportService.getNewClients(filter);
            model.addAttribute("clients", clients != null ? clients : java.util.Collections.emptyList());
            model.addAttribute("totalCount", clients != null ? clients.size() : 0);
        } catch (Exception e) {
            model.addAttribute("clients", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/new-clients";
    }

    // 14. История клиента
    @GetMapping("/person-history")
    public String personHistory(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            Model model) {
        try {
            if (firstName != null && lastName != null && !firstName.trim().isEmpty() && !lastName.trim().isEmpty()) {
                ReportPersonHistoryFilter filter = new ReportPersonHistoryFilter(firstName.trim(), lastName.trim());
                var history = reportService.getPersonHistory(filter);
                model.addAttribute("history", history != null ? history : java.util.Collections.emptyList());
                model.addAttribute("totalCount", history != null ? history.size() : 0);
            }
        } catch (Exception e) {
            model.addAttribute("history", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/person-history";
    }

    // 15. Кто занимал номер
    @GetMapping("/room-occupants")
    public String roomOccupants(
            @RequestParam(required = false) Integer roomId,
            @RequestParam(required = false) LocalDate dateFrom,
            @RequestParam(required = false) LocalDate dateTo,
            Model model) {
        model.addAttribute("rooms", roomRepository.findAllWithAssociations());
        try {
            if (roomId != null) {
                ReportRoomOccupantsFilter filter = new ReportRoomOccupantsFilter(roomId, dateFrom, dateTo);
                var occupants = reportService.getRoomOccupants(filter);
                model.addAttribute("occupants", occupants != null ? occupants : java.util.Collections.emptyList());
                model.addAttribute("totalCount", occupants != null ? occupants.size() : 0);
            }
        } catch (Exception e) {
            model.addAttribute("occupants", java.util.Collections.emptyList());
            model.addAttribute("totalCount", 0);
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/room-occupants";
    }

    // 16. Доля партнёров
    @GetMapping("/partners-share")
    public String partnersShare(Model model) {
        try {
            ReportPartnersShareFilter filter = new ReportPartnersShareFilter();
            model.addAttribute("share", reportService.getPartnersShare(filter));
        } catch (Exception e) {
            model.addAttribute("share", new ru.hotel.lake.dto.report.PartnersShareDto(0L, 0L, java.math.BigDecimal.ZERO));
            model.addAttribute("error", "Ошибка при выполнении запроса: " + e.getMessage());
        }
        return "reports/partners-share";
    }
}

