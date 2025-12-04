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
import ru.hotel.lake.entity.CheckIn;
import ru.hotel.lake.repository.BookingRepository;
import ru.hotel.lake.service.CheckInService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/check-ins")
@RequiredArgsConstructor
public class CheckInAdminController {
    private final CheckInService service;
    private final BookingRepository bookingRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<CheckIn> checkIns = service.findAll(pageable);
        model.addAttribute("checkIns", checkIns);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", checkIns.getTotalPages());
        model.addAttribute("totalItems", checkIns.getTotalElements());
        PaginationUtil.apply(model, page, checkIns.getTotalPages());
        return "admin/check-ins/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("checkIn", CheckIn.builder().build());
        model.addAttribute("bookings", bookingRepository.findAll());
        return "admin/check-ins/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(checkIn -> {
                    model.addAttribute("checkIn", checkIn);
                    model.addAttribute("bookings", bookingRepository.findAll());
                    return "admin/check-ins/form";
                })
                .orElse("redirect:/admin/check-ins");
    }

    @PostMapping
    public String save(@ModelAttribute CheckIn checkIn,
                      @RequestParam(required = false) Integer bookingId,
                      RedirectAttributes redirectAttributes) {
        try {
            if (bookingId != null) {
                checkIn.setBooking(bookingRepository.findById(bookingId).orElse(null));
            }
            service.save(checkIn);
            redirectAttributes.addFlashAttribute("success", "Заселение успешно сохранено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/check-ins";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Заселение успешно удалено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/check-ins";
    }
}

