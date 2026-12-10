
package com.hairstylist.salonbooking.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.NotificationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class NotificationModelAdvice {

    private final NotificationService notificationService;

    public NotificationModelAdvice(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    @ModelAttribute
    public void addNotificationCount(
            HttpServletRequest request,
            Model model) {

        long count = 0;

        HttpSession session = request.getSession(false);

        if (session != null) {

            Object loggedIn =
                    session.getAttribute("loggedInCustomer");

            if (loggedIn instanceof Customer customer
                    && "CUSTOMER".equals(customer.getRole())) {

                count = notificationService.getUnreadCount(
                        customer.getId());
            }
        }

        model.addAttribute("unreadNotificationCount", count);
    }
}
