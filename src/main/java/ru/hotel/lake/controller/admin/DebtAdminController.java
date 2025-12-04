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
import ru.hotel.lake.entity.Debt;
import ru.hotel.lake.repository.GuestRepository;
import ru.hotel.lake.service.DebtService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/debts")
@RequiredArgsConstructor
public class DebtAdminController {
    private final DebtService service;
    private final GuestRepository guestRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Debt> debts = service.findAll(pageable);
        model.addAttribute("debts", debts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", debts.getTotalPages());
        model.addAttribute("totalItems", debts.getTotalElements());
        PaginationUtil.apply(model, page, debts.getTotalPages());
        return "admin/debts/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("debt", Debt.builder().build());
        model.addAttribute("guests", guestRepository.findAllForEditing());
        return "admin/debts/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(debt -> {
                    model.addAttribute("debt", debt);
                    model.addAttribute("guests", guestRepository.findAllForEditing());
                    return "admin/debts/form";
                })
                .orElse("redirect:/admin/debts");
    }

    @PostMapping
    public String save(@ModelAttribute Debt debt,
                      @RequestParam(required = false) Integer guestId,
                      RedirectAttributes redirectAttributes) {
        try {
            if (guestId != null) {
                debt.setGuest(guestRepository.findById(guestId).orElse(null));
            }
            service.save(debt);
            redirectAttributes.addFlashAttribute("success", "Долг успешно сохранен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/debts";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Долг успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/debts";
    }
}

