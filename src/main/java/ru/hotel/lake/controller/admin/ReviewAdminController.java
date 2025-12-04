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
import ru.hotel.lake.entity.Review;
import ru.hotel.lake.repository.BookingRepository;
import ru.hotel.lake.service.ReviewService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/reviews")
@RequiredArgsConstructor
public class ReviewAdminController {
    private final ReviewService service;
    private final BookingRepository bookingRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Review> reviews = service.findAll(pageable);
        model.addAttribute("reviews", reviews);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", reviews.getTotalPages());
        model.addAttribute("totalItems", reviews.getTotalElements());
        PaginationUtil.apply(model, page, reviews.getTotalPages());
        return "admin/reviews/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("review", Review.builder().build());
        model.addAttribute("bookings", bookingRepository.findAll());
        return "admin/reviews/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(review -> {
                    model.addAttribute("review", review);
                    model.addAttribute("bookings", bookingRepository.findAll());
                    return "admin/reviews/form";
                })
                .orElse("redirect:/admin/reviews");
    }

    @PostMapping
    public String save(@ModelAttribute Review review,
                      @RequestParam(required = false) Integer bookingId,
                      RedirectAttributes redirectAttributes) {
        try {
            if (bookingId != null) {
                review.setBooking(bookingRepository.findById(bookingId).orElse(null));
            }
            service.save(review);
            redirectAttributes.addFlashAttribute("success", "Отзыв успешно сохранен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/reviews";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Отзыв успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/reviews";
    }
}

