package com.hairstylist.salonbooking.controller;

import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.CustomerService;
import com.hairstylist.salonbooking.service.EmailService;
import com.hairstylist.salonbooking.service.PasswordResetService;

@Controller
public class ForgotPasswordController {

    private static final Logger logger =
            LoggerFactory.getLogger(ForgotPasswordController.class);

    private final PasswordResetService passwordResetService;
    private final EmailService emailService;
    private final CustomerService customerService;

    public ForgotPasswordController(
            PasswordResetService passwordResetService,
            EmailService emailService,
            CustomerService customerService) {

        this.passwordResetService = passwordResetService;
        this.emailService = emailService;
        this.customerService = customerService;
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {

        try {
            String token =
                    passwordResetService.createResetToken(email);

            if (token != null) {

                Customer customer =
                        customerService.getCustomerByEmail(email.trim());

                emailService.sendPasswordResetEmail(
                        customer.getEmail(),
                        customer.getName(),
                        token);
            }

        } catch (MailException e) {

            logger.error("Unable to send password reset email.", e);

        } catch (Exception e) {

            logger.error("Password reset request failed.", e);
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "If an account exists with that email, "
                + "a password reset link will be sent.");

        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(
            @RequestParam(required = false) String token,
            Model model) {

        if (!passwordResetService.isValidToken(token)) {
            model.addAttribute(
                    "errorMessage",
                    "Invalid or expired password reset link.");

            return "reset-password";
        }

        model.addAttribute("token", token);

        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(
            @RequestParam String token,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes,
            Model model) {

        try {

            if (!newPassword.equals(confirmPassword)) {

                throw new IllegalArgumentException(
                        "Passwords do not match.");
            }

            passwordResetService.resetPassword(
                    token,
                    newPassword);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Password changed successfully. Please log in.");

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorMessage", e.getMessage());

            if (passwordResetService.isValidToken(token)) {
                model.addAttribute("token", token);
            }

            return "reset-password";
        }
    }
}