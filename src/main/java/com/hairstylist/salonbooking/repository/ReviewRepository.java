package com.hairstylist.salonbooking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hairstylist.salonbooking.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByAppointment_Id(Long appointmentId);

    List<Review> findByCustomer_IdOrderByCreatedAtDesc(Long customerId);

    List<Review> findAllByOrderByCreatedAtDesc();
}