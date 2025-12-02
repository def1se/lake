package ru.hotel.lake.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("title", "Гостиничный комплекс");
        return "home";
    }

    @GetMapping("/author")
    public String authorInfo(Model model) {
        model.addAttribute("title", "Информация об авторе");
        model.addAttribute("author", "Ашиток Сергей Максимович");
        model.addAttribute("group", "Группа: ВИАС41");
        return "author";
    }
}
