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
import ru.hotel.lake.entity.Service;
import ru.hotel.lake.service.ServiceService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/services")
@RequiredArgsConstructor
public class ServiceAdminController {
    private final ServiceService service;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Service> services = service.findAll(pageable);
        model.addAttribute("services", services);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", services.getTotalPages());
        model.addAttribute("totalItems", services.getTotalElements());
        PaginationUtil.apply(model, page, services.getTotalPages());
        return "admin/services/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("service", Service.builder().build());
        return "admin/services/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(service -> {
                    model.addAttribute("service", service);
                    return "admin/services/form";
                })
                .orElse("redirect:/admin/services");
    }

    @PostMapping
    public String save(@ModelAttribute Service service, RedirectAttributes redirectAttributes) {
        try {
            this.service.save(service);
            redirectAttributes.addFlashAttribute("success", "Услуга успешно сохранена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/services";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Услуга успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/services";
    }
}

