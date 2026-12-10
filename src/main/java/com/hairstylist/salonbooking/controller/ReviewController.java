
package com.hairstylist.salonbooking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.ReviewService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Display the review form.
    @GetMapping("/appointment/{appointmentId}")
    public String showReviewForm(
            @PathVariable Long appointmentId,
            HttpServletRequest request,
            Model model,
            RedirectAttributes redirectAttributes) {

        Customer customer = getLoggedInCustomer(request);

        if (customer == null) {
            return "redirect:/login";
        }

        try {
            var appointment =
                    reviewService.getReviewableAppointment(
                            appointmentId, customer);

            // Check whether the appointment already has a review.
            if (reviewService.hasReview(appointmentId)) {

                redirectAttributes.addFlashAttribute(
                        "info",
                        "You have already reviewed this appointment.");

                return "redirect:/reviews/my-reviews";
            }

            model.addAttribute("appointment", appointment);

            return "review-form";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/my-appointments";
        }
    }

    // Submit the review.
    @PostMapping("/appointment/{appointmentId}")
    public String submitReview(
            @PathVariable Long appointmentId,
            @RequestParam int rating,
            @RequestParam String comment,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        Customer customer = getLoggedInCustomer(request);

        if (customer == null) {
            return "redirect:/login";
        }

        try {
            reviewService.submitReview(
                    appointmentId,
                    customer,
                    rating,
                    comment);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your review has been submitted successfully!");

            // Correct redirect to My Reviews page.
            return "redirect:/reviews/my-reviews";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/reviews/appointment/" + appointmentId;
        }
    }

    // Display reviews submitted by the logged-in customer.
    @GetMapping("/my-reviews")
    public String myReviews(
            HttpServletRequest request,
            Model model) {

        Customer customer = getLoggedInCustomer(request);

        if (customer == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "reviews",
                reviewService.getCustomerReviews(customer.getId()));

        return "my-reviews";
    }

    // Get the currently logged-in customer from the session.
    private Customer getLoggedInCustomer(
            HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object customer =
                session.getAttribute("loggedInCustomer");

        if (customer instanceof Customer) {
            return (Customer) customer;
        }

        return null;
    }
}
