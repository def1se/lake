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
import ru.hotel.lake.entity.RoomType;
import ru.hotel.lake.service.RoomTypeService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/room-types")
@RequiredArgsConstructor
public class RoomTypeAdminController {
    private final RoomTypeService service;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<RoomType> roomTypes = service.findAll(pageable);
        model.addAttribute("roomTypes", roomTypes);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", roomTypes.getTotalPages());
        model.addAttribute("totalItems", roomTypes.getTotalElements());
        PaginationUtil.apply(model, page, roomTypes.getTotalPages());
        return "admin/room-types/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("roomType", RoomType.builder().build());
        return "admin/room-types/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(roomType -> {
                    model.addAttribute("roomType", roomType);
                    return "admin/room-types/form";
                })
                .orElse("redirect:/admin/room-types");
    }

    @PostMapping
    public String save(@ModelAttribute RoomType roomType, RedirectAttributes redirectAttributes) {
        try {
            service.save(roomType);
            redirectAttributes.addFlashAttribute("success", "Тип номера успешно сохранен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/room-types";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Тип номера успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/room-types";
    }
}

