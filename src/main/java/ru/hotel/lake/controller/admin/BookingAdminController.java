package ru.hotel.lake.controller.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.hotel.lake.entity.Booking;
import ru.hotel.lake.repository.GuestRepository;
import ru.hotel.lake.repository.HotelBuildingRepository;
import ru.hotel.lake.repository.OrganizationRepository;
import ru.hotel.lake.service.BookingService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/bookings")
@RequiredArgsConstructor
public class BookingAdminController {
    private final BookingService service;
    private final GuestRepository guestRepository;
    private final HotelBuildingRepository hotelRepository;
    private final OrganizationRepository organizationRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Booking> bookings = service.findAll(pageable);
        model.addAttribute("bookings", bookings);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookings.getTotalPages());
        model.addAttribute("totalItems", bookings.getTotalElements());
        PaginationUtil.apply(model, page, bookings.getTotalPages());
        return "admin/bookings/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("booking", Booking.builder().build());
        model.addAttribute("guests", guestRepository.findAllForEditing());
        model.addAttribute("hotels", hotelRepository.findAll());
        model.addAttribute("organizations", organizationRepository.findAll());
        return "admin/bookings/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(booking -> {
                    model.addAttribute("booking", booking);
                    model.addAttribute("guests", guestRepository.findAllForEditing());
                    model.addAttribute("hotels", hotelRepository.findAll());
                    model.addAttribute("organizations", organizationRepository.findAll());
                    return "admin/bookings/form";
                })
                .orElse("redirect:/admin/bookings");
    }

    @PostMapping
    public String save(@ModelAttribute Booking booking,
                      @RequestParam(required = false) Integer guestId,
                      @RequestParam(required = false) Integer organizationId,
                      @RequestParam(required = false) Integer hotelId,
                      RedirectAttributes redirectAttributes) {
        try {
            if (guestId != null) {
                booking.setGuest(guestRepository.findById(guestId).orElse(null));
            } else {
                booking.setGuest(null);
            }
            if (organizationId != null) {
                booking.setOrganization(organizationRepository.findById(organizationId).orElse(null));
            } else {
                booking.setOrganization(null);
            }
            if (hotelId != null) {
                booking.setHotel(hotelRepository.findById(hotelId).orElse(null));
            }
            service.save(booking);
            redirectAttributes.addFlashAttribute("success", "Бронирование успешно сохранено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Бронирование успешно удалено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/bookings";
    }
}

