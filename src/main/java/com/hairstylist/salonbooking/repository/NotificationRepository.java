
package com.hairstylist.salonbooking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hairstylist.salonbooking.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByCustomer_IdOrderByCreatedAtDesc(
            Long customerId);

    long countByCustomer_IdAndReadStatusFalse(
            Long customerId);

    Optional<Notification> findByIdAndCustomer_Id(
            Long id, Long customerId);

    List<Notification> findByCustomer_IdAndReadStatusFalse(
            Long customerId);
}
