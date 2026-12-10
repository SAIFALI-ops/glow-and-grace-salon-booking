package com.hairstylist.salonbooking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.SalonServiceService;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final SalonServiceService salonServiceService;

    public HomeController(SalonServiceService salonServiceService) {
        this.salonServiceService = salonServiceService;
    }

    @GetMapping("/")
    public String home(HttpSession session, Model model) {

        Customer customer =
                (Customer) session.getAttribute("loggedInCustomer");

        model.addAttribute("customer", customer);

        model.addAttribute("services",
                salonServiceService.getAllServices());

        return "home";
    }
}