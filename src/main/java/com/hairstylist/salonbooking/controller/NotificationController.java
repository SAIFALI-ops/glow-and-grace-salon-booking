
package com.hairstylist.salonbooking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.NotificationService;

import jakarta.servlet.http.HttpSession;

@Controller
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    private Customer getCustomer(HttpSession session) {

        Object loggedIn = session.getAttribute("loggedInCustomer");

        if (loggedIn instanceof Customer customer
                && "CUSTOMER".equals(customer.getRole())) {

            return customer;
        }

        return null;
    }

    // Show notifications
    @GetMapping("/notifications")
    public String showNotifications(
            HttpSession session,
            Model model) {

        Customer customer = getCustomer(session);

        if (customer == null) {
            return session.getAttribute("loggedInCustomer") == null
                    ? "redirect:/login"
                    : "redirect:/admin";
        }

        model.addAttribute(
                "notifications",
                notificationService.getCustomerNotifications(
                        customer.getId()));

        model.addAttribute(
                "unreadCount",
                notificationService.getUnreadCount(customer.getId()));

        return "my-notifications";
    }

    // Mark one notification as read
    @PostMapping("/notifications/{id}/read")
    public String markAsRead(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Customer customer = getCustomer(session);

        if (customer == null) {
            return session.getAttribute("loggedInCustomer") == null
                    ? "redirect:/login"
                    : "redirect:/admin";
        }

        try {
            notificationService.markAsRead(id, customer.getId());

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/notifications";
    }

    // Mark all notifications as read
    @PostMapping("/notifications/read-all")
    public String markAllAsRead(HttpSession session) {

        Customer customer = getCustomer(session);

        if (customer == null) {
            return session.getAttribute("loggedInCustomer") == null
                    ? "redirect:/login"
                    : "redirect:/admin";
        }

        notificationService.markAllAsRead(customer.getId());

        return "redirect:/notifications";
    }
}
