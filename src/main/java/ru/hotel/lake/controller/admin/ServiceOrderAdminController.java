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
import ru.hotel.lake.entity.ServiceOrder;
import ru.hotel.lake.repository.BookingRepository;
import ru.hotel.lake.repository.ServiceRepository;
import ru.hotel.lake.service.ServiceOrderService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/service-orders")
@RequiredArgsConstructor
public class ServiceOrderAdminController {
    private final ServiceOrderService service;
    private final BookingRepository bookingRepository;
    private final ServiceRepository serviceRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<ServiceOrder> serviceOrders = service.findAll(pageable);
        model.addAttribute("serviceOrders", serviceOrders);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", serviceOrders.getTotalPages());
        model.addAttribute("totalItems", serviceOrders.getTotalElements());
        PaginationUtil.apply(model, page, serviceOrders.getTotalPages());
        return "admin/service-orders/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("serviceOrder", ServiceOrder.builder().build());
        model.addAttribute("bookings", bookingRepository.findAll());
        model.addAttribute("services", serviceRepository.findAll());
        return "admin/service-orders/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(serviceOrder -> {
                    model.addAttribute("serviceOrder", serviceOrder);
                    model.addAttribute("bookings", bookingRepository.findAll());
                    model.addAttribute("services", serviceRepository.findAll());
                    return "admin/service-orders/form";
                })
                .orElse("redirect:/admin/service-orders");
    }

    @PostMapping
    public String save(@ModelAttribute ServiceOrder serviceOrder,
                      @RequestParam(required = false) Integer bookingId,
                      @RequestParam(required = false) Integer serviceId,
                      RedirectAttributes redirectAttributes) {
        try {
            if (bookingId != null) {
                serviceOrder.setBooking(bookingRepository.findById(bookingId).orElse(null));
            }
            if (serviceId != null) {
                serviceOrder.setService(serviceRepository.findById(serviceId).orElse(null));
            }
            service.save(serviceOrder);
            redirectAttributes.addFlashAttribute("success", "Заказ услуги успешно сохранен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/service-orders";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Заказ услуги успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/service-orders";
    }
}

