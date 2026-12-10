
package com.hairstylist.salonbooking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.hairstylist.salonbooking.service.CustomerService;
import com.hairstylist.salonbooking.entity.Customer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    private final CustomerService customerService;

    public LoginController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String loginCustomer(
            @RequestParam String email,
            @RequestParam String password,
            Model model,
            HttpSession session,
            HttpServletRequest request) {

        Customer customer = customerService.getCustomerByEmail(email);

        if (customer != null
                && customerService.loginCustomer(email, password)) {

            // Change the session ID after successful authentication.
            request.changeSessionId();

            session.setAttribute("loggedInCustomer", customer);

            return "redirect:/";
        }

        model.addAttribute("error", "Invalid email or password");

        return "login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {

        if (session != null) {
            session.invalidate();
        }

        return "redirect:/login";
    }
}
