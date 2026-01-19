package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.service.BookingService;


@Controller
public class HotelController {

    @Autowired
    private BookingService bookingService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("rooms", bookingService.getAllRooms());
        return "index";
    }
    @PostMapping("/book")
    public String bookRooms(@RequestParam int count) {
        bookingService.bookRooms(count);
        return "redirect:/";
    }


    @PostMapping("/reset")
    public String reset() {
        bookingService.resetRooms();
        return "redirect:/";
    }

    @PostMapping("/random")
    public String random() {
        bookingService.randomOccupy();
        return "redirect:/";
    }
}
