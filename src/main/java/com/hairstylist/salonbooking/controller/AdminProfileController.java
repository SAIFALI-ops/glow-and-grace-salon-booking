
package com.hairstylist.salonbooking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.CustomerService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminProfileController {

    private final CustomerService customerService;

    public AdminProfileController(CustomerService customerService) {
        this.customerService = customerService;
    }

    private Customer getAdmin(HttpSession session) {

        if (session == null) {
            return null;
        }

        Object loggedInUser =
                session.getAttribute("loggedInCustomer");

        if (!(loggedInUser instanceof Customer)) {
            return null;
        }

        Customer admin = (Customer) loggedInUser;

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            return null;
        }

        return admin;
    }

    @GetMapping("/admin/profile")
    public String viewAdminProfile(
            HttpSession session,
            Model model) {

        Customer admin = getAdmin(session);

        if (admin == null) {
            return "redirect:/login";
        }

        Customer freshAdmin =
                customerService.getCustomerById(admin.getId());

        model.addAttribute("admin", freshAdmin);

        return "admin-profile";
    }

    @PostMapping("/admin/profile/update")
    public String updateAdminProfile(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Customer admin = getAdmin(session);

        if (admin == null) {
            return "redirect:/login";
        }

        try {

            Customer updatedAdmin =
                    customerService.updateCustomerProfile(
                            admin.getId(),
                            name,
                            email,
                            phone);

            session.setAttribute("loggedInCustomer", updatedAdmin);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Admin profile updated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/profile";
    }

    @PostMapping("/admin/profile/change-password")
    public String changeAdminPassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Customer admin = getAdmin(session);

        if (admin == null) {
            return "redirect:/login";
        }

        try {

            if (!newPassword.equals(confirmPassword)) {
                throw new IllegalArgumentException(
                        "New password and confirm password do not match.");
            }

            customerService.changePassword(
                    admin.getId(),
                    currentPassword,
                    newPassword);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Admin password changed successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/admin/profile";
    }
}
