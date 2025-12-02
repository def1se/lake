package ru.hotel.lake.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.hotel.lake.entity.Booking;
import ru.hotel.lake.entity.Guest;
import ru.hotel.lake.entity.HotelBuilding;
import ru.hotel.lake.entity.Organization;
import ru.hotel.lake.repository.GuestRepository;
import ru.hotel.lake.repository.HotelBuildingRepository;
import ru.hotel.lake.repository.OrganizationRepository;
import ru.hotel.lake.service.BookingService;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;
    private final GuestRepository guestRepository;
    private final HotelBuildingRepository hotelBuildingRepository;
    private final OrganizationRepository organizationRepository;

    @GetMapping
    public String getAllBookings(Model model) {
        List<Booking> bookings = bookingService.findAll();
        model.addAttribute("bookings", bookings);
        model.addAttribute("title", "Все бронирования");
        return "booking";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("booking", Booking.builder()
                .checkIn(LocalDate.now())
                .checkOut(LocalDate.now().plusDays(1))
                .guestsCount(1)
                .totalPrice(0.0)
                .status("confirmed")
                .isCancelled(false)
                .build());
        model.addAttribute("selectedGuestId", null);
        model.addAttribute("selectedHotelId", null);
        model.addAttribute("selectedOrganizationId", null);
        model.addAttribute("guests", guestRepository.findAllDistinctByOrderByLastNameAscFirstNameAsc());
        model.addAttribute("hotels", hotelBuildingRepository.findAllByOrderByName());
        model.addAttribute("organizations", organizationRepository.findAllByOrderByName());
        model.addAttribute("title", "Добавить бронирование");
        return "booking-form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return bookingService.findById(id)
                .map(booking -> {
                    // Принудительная инициализация LAZY-ассоциаций
                    if (booking.getGuest() != null) {
                        booking.getGuest().getFullName(); // Инициализация
                    }
                    if (booking.getHotel() != null) {
                        booking.getHotel().getName(); // Инициализация
                    }
                    if (booking.getOrganization() != null) {
                        booking.getOrganization().getName(); // Инициализация
                    }
                    
                    // Логирование для отладки
                    System.out.println("Editing booking ID: " + booking.getId());
                    System.out.println("Guest ID: " + (booking.getGuest() != null ? booking.getGuest().getId() : "null"));
                    System.out.println("Hotel ID: " + (booking.getHotel() != null ? booking.getHotel().getId() : "null"));
                    System.out.println("Organization ID: " + (booking.getOrganization() != null ? booking.getOrganization().getId() : "null"));
                    System.out.println("CheckIn: " + booking.getCheckIn());
                    System.out.println("CheckOut: " + booking.getCheckOut());
                    System.out.println("GuestsCount: " + booking.getGuestsCount());
                    System.out.println("TotalPrice: " + booking.getTotalPrice());
                    System.out.println("Status: " + booking.getStatus());
                    
                    model.addAttribute("booking", booking);
                    // Передаем ID отдельно для более надежного сравнения в шаблоне
                    model.addAttribute("selectedGuestId", booking.getGuest() != null ? booking.getGuest().getId() : null);
                    model.addAttribute("selectedHotelId", booking.getHotel() != null ? booking.getHotel().getId() : null);
                    model.addAttribute("selectedOrganizationId", booking.getOrganization() != null ? booking.getOrganization().getId() : null);
                    // Для редактирования используем метод, который сохраняет все уникальные ID
                    model.addAttribute("guests", guestRepository.findAllForEditing());
                    model.addAttribute("hotels", hotelBuildingRepository.findAllByOrderByName());
                    model.addAttribute("organizations", organizationRepository.findAllByOrderByName());
                    model.addAttribute("title", "Редактировать бронирование");
                    return "booking-form";
                })
                .orElse("redirect:/bookings");
    }

    @PostMapping
    public String createBooking(
            @RequestParam(required = false) Integer guestId,
            @RequestParam(required = false) Integer organizationId,
            @RequestParam Integer hotelId,
            @RequestParam LocalDate checkIn,
            @RequestParam LocalDate checkOut,
            @RequestParam Integer guestsCount,
            @RequestParam Double totalPrice,
            @RequestParam(required = false, defaultValue = "confirmed") String status,
            RedirectAttributes redirectAttributes) {
        try {
            Guest guest = guestId != null ? guestRepository.findById(guestId).orElse(null) : null;
            Organization organization = organizationId != null ? organizationRepository.findById(organizationId).orElse(null) : null;
            HotelBuilding hotel = hotelBuildingRepository.findById(hotelId).orElseThrow(() -> new IllegalArgumentException("Отель не найден"));

            Booking booking = Booking.builder()
                    .guest(guest)
                    .organization(organization)
                    .hotel(hotel)
                    .checkIn(checkIn)
                    .checkOut(checkOut)
                    .guestsCount(guestsCount)
                    .totalPrice(totalPrice)
                    .status(status)
                    .isCancelled(false)
                    .build();

            bookingService.save(booking);
            redirectAttributes.addFlashAttribute("success", "Бронирование успешно создано");
            return "redirect:/bookings";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при создании бронирования: " + e.getMessage());
            return "redirect:/bookings/new";
        }
    }

    @PostMapping("/{id}")
    public String updateBooking(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer guestId,
            @RequestParam(required = false) Integer organizationId,
            @RequestParam Integer hotelId,
            @RequestParam LocalDate checkIn,
            @RequestParam LocalDate checkOut,
            @RequestParam Integer guestsCount,
            @RequestParam Double totalPrice,
            @RequestParam(required = false, defaultValue = "confirmed") String status,
            RedirectAttributes redirectAttributes) {
        try {
            Booking booking = bookingService.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Бронирование не найдено"));

            Guest guest = guestId != null ? guestRepository.findById(guestId).orElse(null) : null;
            Organization organization = organizationId != null ? organizationRepository.findById(organizationId).orElse(null) : null;
            HotelBuilding hotel = hotelBuildingRepository.findById(hotelId).orElseThrow(() -> new IllegalArgumentException("Отель не найден"));

            booking.setGuest(guest);
            booking.setOrganization(organization);
            booking.setHotel(hotel);
            booking.setCheckIn(checkIn);
            booking.setCheckOut(checkOut);
            booking.setGuestsCount(guestsCount);
            booking.setTotalPrice(totalPrice);
            booking.setStatus(status);

            bookingService.save(booking);
            redirectAttributes.addFlashAttribute("success", "Бронирование успешно обновлено");
            return "redirect:/bookings";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении бронирования: " + e.getMessage());
            return "redirect:/bookings/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteBooking(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            bookingService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Бронирование успешно удалено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении бронирования: " + e.getMessage());
        }
        return "redirect:/bookings";
    }
}
