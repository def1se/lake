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
import ru.hotel.lake.entity.Statistics;
import ru.hotel.lake.repository.RoomRepository;
import ru.hotel.lake.service.StatisticsService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/statistics")
@RequiredArgsConstructor
public class StatisticsAdminController {
    private final StatisticsService service;
    private final RoomRepository roomRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Statistics> statistics = service.findAll(pageable);
        model.addAttribute("statistics", statistics);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", statistics.getTotalPages());
        model.addAttribute("totalItems", statistics.getTotalElements());
        PaginationUtil.apply(model, page, statistics.getTotalPages());
        return "admin/statistics/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("statistic", Statistics.builder().build());
        model.addAttribute("rooms", roomRepository.findAll());
        return "admin/statistics/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(statistic -> {
                    model.addAttribute("statistic", statistic);
                    model.addAttribute("rooms", roomRepository.findAll());
                    return "admin/statistics/form";
                })
                .orElse("redirect:/admin/statistics");
    }

    @PostMapping
    public String save(@ModelAttribute Statistics statistic,
                      @RequestParam(required = false) Integer roomId,
                      RedirectAttributes redirectAttributes) {
        try {
            if (roomId != null) {
                statistic.setRoom(roomRepository.findById(roomId).orElse(null));
            }
            service.save(statistic);
            redirectAttributes.addFlashAttribute("success", "Статистика успешно сохранена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/statistics";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Статистика успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/statistics";
    }
}

