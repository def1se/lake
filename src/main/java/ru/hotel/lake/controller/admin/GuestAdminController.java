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
import ru.hotel.lake.entity.Guest;
import ru.hotel.lake.service.GuestService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/guests")
@RequiredArgsConstructor
public class GuestAdminController {
    private final GuestService service;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        if (page < 0) page = 0;
        if (size < 1) size = 10;

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Guest> guests = service.findAll(pageable);

        model.addAttribute("guests", guests);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", guests.getTotalPages());
        model.addAttribute("totalItems", guests.getTotalElements());
        PaginationUtil.apply(model, page, guests.getTotalPages());
        return "admin/guests/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("guest", Guest.builder().build());
        return "admin/guests/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(guest -> {
                    model.addAttribute("guest", guest);
                    return "admin/guests/form";
                })
                .orElse("redirect:/admin/guests");
    }

    @PostMapping
    public String save(@ModelAttribute Guest guest, RedirectAttributes redirectAttributes) {
        try {
            service.save(guest);
            redirectAttributes.addFlashAttribute("success", "Гость успешно сохранен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/guests";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Гость успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/guests";
    }
}

