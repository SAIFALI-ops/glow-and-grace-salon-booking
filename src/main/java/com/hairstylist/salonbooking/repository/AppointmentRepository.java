
package com.hairstylist.salonbooking.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hairstylist.salonbooking.entity.Appointment;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    List<Appointment> findByCustomerId(Long customerId);

    List<Appointment> findByAppointmentDate(LocalDate appointmentDate);

    List<Appointment> findByCustomerIdAndStatusOrderByAppointmentDateDesc(
            Long customerId,
            String status);

    boolean existsByAppointmentDateAndAppointmentTime(
            LocalDate appointmentDate,
            LocalTime appointmentTime);

    boolean existsByAppointmentDateAndAppointmentTimeAndStatus(
            LocalDate appointmentDate,
            LocalTime appointmentTime,
            String status);

    boolean existsBySalonServiceId(Long serviceId);

    @Query("""
            SELECT a FROM Appointment a
            WHERE LOWER(a.customer.name)
            LIKE LOWER(CONCAT('%', :name, '%'))
            """)
    List<Appointment> searchByCustomerName(
            @Param("name") String name);
}
