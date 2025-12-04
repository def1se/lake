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
import ru.hotel.lake.entity.Room;
import ru.hotel.lake.repository.HotelBuildingRepository;
import ru.hotel.lake.repository.RoomTypeRepository;
import ru.hotel.lake.service.RoomService;
import ru.hotel.lake.util.PaginationUtil;

@Controller
@RequestMapping("/admin/rooms")
@RequiredArgsConstructor
public class RoomAdminController {
    private final RoomService service;
    private final HotelBuildingRepository hotelRepository;
    private final RoomTypeRepository roomTypeRepository;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Room> rooms = service.findAll(pageable);
        model.addAttribute("rooms", rooms);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", rooms.getTotalPages());
        model.addAttribute("totalItems", rooms.getTotalElements());
        PaginationUtil.apply(model, page, rooms.getTotalPages());
        return "admin/rooms/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("room", Room.builder().build());
        model.addAttribute("hotels", hotelRepository.findAll());
        model.addAttribute("roomTypes", roomTypeRepository.findAll());
        return "admin/rooms/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model) {
        return service.findById(id)
                .map(room -> {
                    model.addAttribute("room", room);
                    model.addAttribute("hotels", hotelRepository.findAll());
                    model.addAttribute("roomTypes", roomTypeRepository.findAll());
                    return "admin/rooms/form";
                })
                .orElse("redirect:/admin/rooms");
    }

    @PostMapping
    public String save(@ModelAttribute Room room,
                      @RequestParam(required = false) Integer hotelId,
                      @RequestParam(required = false) Integer roomTypeId,
                      RedirectAttributes redirectAttributes) {
        try {
            if (hotelId != null) {
                room.setHotel(hotelRepository.findById(hotelId).orElse(null));
            }
            if (roomTypeId != null) {
                room.setRoomType(roomTypeRepository.findById(roomTypeId).orElse(null));
            }
            service.save(room);
            redirectAttributes.addFlashAttribute("success", "Номер успешно сохранен");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении: " + e.getMessage());
        }
        return "redirect:/admin/rooms";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            service.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Номер успешно удален");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/admin/rooms";
    }
}

