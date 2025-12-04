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
import ru.hotel.lake.entity.Payment;
import ru.hotel.lake.repository.BookingRepository;
import ru.hotel.lake.service.PaymentService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/payments")
@RequiredArgsConstructor
public class PaymentAdminController {
    private final PaymentService service;
    private final BookingRepository bookingRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Payment> payments = service.findAll(pageable);
        model.addAttribute("payments", payments);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", payments.getTotalPages());
        model.addAttribute("totalItems", payments.getTotalElements());
        PaginationUtil.apply(model, page, payments.getTotalPages());
        return "admin/payments/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("payment", Payment.builder().build());
        model.addAttribute("bookings", bookingRepository.findAll());
        return "admin/payments/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(payment -> {
                    model.addAttribute("payment", payment);
                    model.addAttribute("bookings", bookingRepository.findAll());
                    return "admin/payments/form";
                })
                .orElse("redirect:/admin/payments");
    }

    @PostMapping
    public String save(@ModelAttribute Payment payment,
                      @RequestParam(required = false) Integer bookingId,
                      RedirectAttributes redirectAttributes) {
        try {
            if (bookingId != null) {
                payment.setBooking(bookingRepository.findById(bookingId).orElse(null));
            }
            service.save(payment);
            redirectAttributes.addFlashAttribute("success", "Платеж успешно сохранен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/payments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Платеж успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/payments";
    }
}

