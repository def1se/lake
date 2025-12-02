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
import ru.hotel.lake.entity.Organization;
import ru.hotel.lake.service.OrganizationService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/organizations")
@RequiredArgsConstructor
public class OrganizationAdminController {
    private final OrganizationService service;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Organization> organizations = service.findAll(pageable);
        model.addAttribute("organizations", organizations);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", organizations.getTotalPages());
        model.addAttribute("totalItems", organizations.getTotalElements());
        PaginationUtil.apply(model, page, organizations.getTotalPages());
        return "admin/organizations/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("organization", Organization.builder().build());
        return "admin/organizations/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(organization -> {
                    model.addAttribute("organization", organization);
                    return "admin/organizations/form";
                })
                .orElse("redirect:/admin/organizations");
    }

    @PostMapping
    public String save(@ModelAttribute Organization organization, RedirectAttributes redirectAttributes) {
        try {
            service.save(organization);
            redirectAttributes.addFlashAttribute("success", "Организация успешно сохранена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/organizations";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Организация успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/organizations";
    }
}

