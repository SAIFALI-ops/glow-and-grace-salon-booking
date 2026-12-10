
package com.hairstylist.salonbooking.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.entity.Notification;
import com.hairstylist.salonbooking.repository.NotificationRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {

        this.notificationRepository = notificationRepository;
    }

    // Create a notification
    public void createNotification(
            Customer customer,
            String message,
            String type) {

        if (customer == null || customer.getId() == null) {
            throw new IllegalArgumentException(
                    "A valid customer is required.");
        }

        Notification notification = new Notification();

        notification.setCustomer(customer);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReadStatus(false);

        notificationRepository.save(notification);
    }

    // Get all notifications belonging to a customer
    @Transactional(readOnly = true)
    public List<Notification> getCustomerNotifications(
            Long customerId) {

        return notificationRepository
                .findByCustomer_IdOrderByCreatedAtDesc(customerId);
    }

    // Get unread notification count
    @Transactional(readOnly = true)
    public long getUnreadCount(Long customerId) {

        return notificationRepository
                .countByCustomer_IdAndReadStatusFalse(customerId);
    }

    // Mark one notification as read
    @Transactional
    public void markAsRead(Long notificationId, Long customerId) {

        Notification notification = notificationRepository
                .findByIdAndCustomer_Id(notificationId, customerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Notification not found."));

        notification.setReadStatus(true);

        notificationRepository.save(notification);
    }

    // Mark all notifications as read
    @Transactional
    public void markAllAsRead(Long customerId) {

        List<Notification> notifications =
                notificationRepository
                .findByCustomer_IdAndReadStatusFalse(customerId);

        for (Notification notification : notifications) {
            notification.setReadStatus(true);
        }

        notificationRepository.saveAll(notifications);
    }
}
