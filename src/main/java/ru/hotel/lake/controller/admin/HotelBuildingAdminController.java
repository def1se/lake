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
import ru.hotel.lake.entity.HotelBuilding;
import ru.hotel.lake.service.HotelBuildingService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/hotels")
@RequiredArgsConstructor
public class HotelBuildingAdminController {
    private final HotelBuildingService service;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<HotelBuilding> hotels = service.findAll(pageable);
        model.addAttribute("hotels", hotels);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", hotels.getTotalPages());
        model.addAttribute("totalItems", hotels.getTotalElements());
        PaginationUtil.apply(model, page, hotels.getTotalPages());
        return "admin/hotels/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("hotel", HotelBuilding.builder().build());
        return "admin/hotels/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(hotel -> {
                    model.addAttribute("hotel", hotel);
                    return "admin/hotels/form";
                })
                .orElse("redirect:/admin/hotels");
    }

    @PostMapping
    public String save(@ModelAttribute HotelBuilding hotel, RedirectAttributes redirectAttributes) {
        try {
            service.save(hotel);
            redirectAttributes.addFlashAttribute("success", "Корпус отеля успешно сохранен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/hotels";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Корпус отеля успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/hotels";
    }
}

