package com.hairstylist.salonbooking.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hairstylist.salonbooking.entity.Appointment;
import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.entity.Review;
import com.hairstylist.salonbooking.repository.AppointmentRepository;
import com.hairstylist.salonbooking.repository.ReviewRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final AppointmentRepository appointmentRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            AppointmentRepository appointmentRepository) {

        this.reviewRepository = reviewRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // Check whether an appointment is eligible for review.
    public Appointment getReviewableAppointment(
            Long appointmentId, Customer customer) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Appointment not found."));

        if (!appointment.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException(
                    "You are not allowed to review this appointment.");
        }

        if (!"COMPLETED".equalsIgnoreCase(appointment.getStatus())) {
            throw new IllegalArgumentException(
                    "You can review only completed appointments.");
        }

        return appointment;
    }

    // Check whether the appointment already has a review.
    public boolean hasReview(Long appointmentId) {
        return reviewRepository.existsByAppointment_Id(appointmentId);
    }

    // Save a customer's review.
    public void submitReview(
            Long appointmentId,
            Customer customer,
            int rating,
            String comment) {

        Appointment appointment =
                getReviewableAppointment(appointmentId, customer);

        if (reviewRepository.existsByAppointment_Id(appointmentId)) {
            throw new IllegalArgumentException(
                    "You have already reviewed this appointment.");
        }

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Please select a rating between 1 and 5.");
        }

        if (comment == null || comment.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Please write your feedback.");
        }

        if (comment.trim().length() > 1000) {
            throw new IllegalArgumentException(
                    "Feedback cannot exceed 1000 characters.");
        }

        Review review = new Review();

        review.setAppointment(appointment);
        review.setCustomer(customer);
        review.setRating(rating);
        review.setComment(comment.trim());

        reviewRepository.save(review);
    }

    // Get all reviews submitted by one customer.
    public List<Review> getCustomerReviews(Long customerId) {
        return reviewRepository
                .findByCustomer_IdOrderByCreatedAtDesc(customerId);
    }

    // Get all reviews for the admin.
    public List<Review> getAllReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }
}