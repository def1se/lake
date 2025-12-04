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
import ru.hotel.lake.entity.Contract;
import ru.hotel.lake.repository.OrganizationRepository;
import ru.hotel.lake.service.ContractService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/contracts")
@RequiredArgsConstructor
public class ContractAdminController {
    private final ContractService service;
    private final OrganizationRepository organizationRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Contract> contracts = service.findAll(pageable);
        model.addAttribute("contracts", contracts);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", contracts.getTotalPages());
        model.addAttribute("totalItems", contracts.getTotalElements());
        PaginationUtil.apply(model, page, contracts.getTotalPages());
        return "admin/contracts/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("contract", Contract.builder().build());
        model.addAttribute("organizations", organizationRepository.findAll());
        return "admin/contracts/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(contract -> {
                    model.addAttribute("contract", contract);
                    model.addAttribute("organizations", organizationRepository.findAll());
                    return "admin/contracts/form";
                })
                .orElse("redirect:/admin/contracts");
    }

    @PostMapping
    public String save(@ModelAttribute Contract contract,
                      @RequestParam(required = false) Integer organizationId,
                      RedirectAttributes redirectAttributes) {
        try {
            if (organizationId != null) {
                contract.setOrganization(organizationRepository.findById(organizationId).orElse(null));
            }
            service.save(contract);
            redirectAttributes.addFlashAttribute("success", "Договор успешно сохранен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/contracts";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Договор успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/contracts";
    }
}

