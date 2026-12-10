package com.hairstylist.salonbooking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.hairstylist.salonbooking.service.ReviewService;

@Controller
@RequestMapping("/admin")
public class AdminReviewController {

    private final ReviewService reviewService;

    public AdminReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/reviews")
    public String viewAllReviews(Model model) {

        model.addAttribute("reviews", reviewService.getAllReviews());

        return "admin-reviews";
    }
}