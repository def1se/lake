package ru.hotel.lake.util;

import org.springframework.ui.Model;

public final class PaginationUtil {

    private static final int WINDOW_SIZE = 7;

    private PaginationUtil() {
    }

    public static void apply(Model model, int currentPage, int totalPages) {
        int startPage = 0;
        int endPage = totalPages > 0 ? totalPages - 1 : 0;

        if (totalPages > 0) {
            startPage = Math.max(0, currentPage - WINDOW_SIZE / 2);
            endPage = Math.min(totalPages - 1, startPage + WINDOW_SIZE - 1);
            if (endPage - startPage < WINDOW_SIZE - 1) {
                startPage = Math.max(0, endPage - WINDOW_SIZE + 1);
            }
        } else {
            endPage = -1;
        }

        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
    }
}

