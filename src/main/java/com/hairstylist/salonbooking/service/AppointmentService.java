
package com.hairstylist.salonbooking.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hairstylist.salonbooking.entity.Appointment;
import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.entity.SalonService;
import com.hairstylist.salonbooking.repository.AppointmentRepository;
import com.hairstylist.salonbooking.repository.SalonServiceRepository;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final SalonServiceRepository salonServiceRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    private static final List<LocalTime> AVAILABLE_TIME_SLOTS = List.of(
            LocalTime.of(10, 0),
            LocalTime.of(11, 0),
            LocalTime.of(12, 0),
            LocalTime.of(14, 0),
            LocalTime.of(15, 0),
            LocalTime.of(16, 0),
            LocalTime.of(17, 0)
    );

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            SalonServiceRepository salonServiceRepository,
            NotificationService notificationService,
            EmailService emailService) {

        this.appointmentRepository = appointmentRepository;
        this.salonServiceRepository = salonServiceRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    // BOOK APPOINTMENT

    @Transactional
    public Appointment bookAppointment(
            Customer customer,
            Long serviceId,
            LocalDate date,
            LocalTime time) {

        if (customer == null || customer.getId() == null) {
            throw new IllegalArgumentException(
                    "Please log in before booking.");
        }

        validateDateTime(date, time);

        if (!AVAILABLE_TIME_SLOTS.contains(time)) {
            throw new IllegalArgumentException(
                    "Please select a valid salon time slot.");
        }

        SalonService salonService = getValidService(serviceId);

        if (!isTimeSlotAvailable(
                date,
                time,
                salonService.getDurationMinutes(),
                null)) {

            throw new IllegalArgumentException(
                    "This appointment overlaps with another booking.");
        }

        Appointment appointment = new Appointment();

        appointment.setCustomer(customer);
        appointment.setSalonService(salonService);
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(time);
        appointment.setStatus("PENDING");

        Appointment saved =
                appointmentRepository.save(appointment);

        notificationService.createNotification(
                customer,
                "Your appointment has been booked successfully "
                + "and is awaiting confirmation. Date: "
                + date + ", Time: " + time,
                "BOOKING");

        emailService.sendBookingEmail(
                customer.getEmail(),
                customer.getName(),
                date.toString(),
                time.toString());

        return saved;
    }

    // GET CUSTOMER APPOINTMENTS

    public List<Appointment> getCustomerAppointments(Long customerId) {
        return appointmentRepository.findByCustomerId(customerId);
    }

    // GET ALL APPOINTMENTS

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // GET APPOINTMENT BY ID

    public Appointment getAppointmentById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Appointment ID is required.");
        }

        return appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Appointment not found."));
    }

    // CANCEL APPOINTMENT BY CUSTOMER

    @Transactional
    public void cancelAppointment(
            Long appointmentId,
            Long customerId) {

        if (appointmentId == null || customerId == null) {
            throw new IllegalArgumentException(
                    "Invalid appointment request.");
        }

        Appointment appointment = getAppointmentById(appointmentId);

        if (!appointment.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException(
                    "You cannot cancel another customer's appointment.");
        }

        if (!"PENDING".equals(appointment.getStatus())
                && !"CONFIRMED".equals(appointment.getStatus())) {

            throw new IllegalArgumentException(
                    "Only pending or confirmed appointments can be cancelled.");
        }

        LocalDateTime appointmentDateTime = LocalDateTime.of(
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime());

        if (!appointmentDateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Past appointments cannot be cancelled.");
        }

        appointment.setStatus("CANCELLED");

        appointmentRepository.save(appointment);

        Customer customer = appointment.getCustomer();

        notificationService.createNotification(
                customer,
                "Your appointment scheduled for "
                + appointment.getAppointmentDate()
                + " at "
                + appointment.getAppointmentTime()
                + " has been cancelled.",
                "CANCELLATION");

        emailService.sendCancellationEmail(
                customer.getEmail(),
                customer.getName(),
                appointment.getAppointmentDate().toString(),
                appointment.getAppointmentTime().toString(),
                false);
    }

    // UPDATE APPOINTMENT STATUS BY ADMIN

    @Transactional
    public void updateAppointmentStatus(
            Long appointmentId,
            String status) {

        if (appointmentId == null || status == null
                || status.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid appointment status request.");
        }

        status = status.trim().toUpperCase(Locale.ROOT);

        Appointment appointment = getAppointmentById(appointmentId);

        String currentStatus = appointment.getStatus();

        if ("CONFIRMED".equals(status)
                || "CANCELLED".equals(status)) {

            if (!"PENDING".equals(currentStatus)) {
                throw new IllegalArgumentException(
                        "Only pending appointments can be updated.");
            }

        } else if ("COMPLETED".equals(status)) {

            if (!"CONFIRMED".equals(currentStatus)) {
                throw new IllegalArgumentException(
                        "Only confirmed appointments can be completed.");
            }

            LocalDateTime appointmentDateTime = LocalDateTime.of(
                    appointment.getAppointmentDate(),
                    appointment.getAppointmentTime());

            if (appointmentDateTime.isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException(
                        "A future appointment cannot be marked completed.");
            }

        } else {
            throw new IllegalArgumentException(
                    "Invalid appointment status.");
        }

        appointment.setStatus(status);
        appointmentRepository.save(appointment);

        Customer customer = appointment.getCustomer();

        String message;

        if ("CONFIRMED".equals(status)) {

            message = "Great news! Your appointment scheduled for "
                    + appointment.getAppointmentDate()
                    + " at "
                    + appointment.getAppointmentTime()
                    + " has been confirmed.";

        } else if ("CANCELLED".equals(status)) {

            message = "Your appointment scheduled for "
                    + appointment.getAppointmentDate()
                    + " at "
                    + appointment.getAppointmentTime()
                    + " has been cancelled by the salon.";

        } else {

            message = "Your appointment scheduled for "
                    + appointment.getAppointmentDate()
                    + " at "
                    + appointment.getAppointmentTime()
                    + " has been marked as completed.";
        }

        notificationService.createNotification(
                customer, message, status);

        if ("CONFIRMED".equals(status)) {

            emailService.sendConfirmationEmail(
                    customer.getEmail(),
                    customer.getName(),
                    appointment.getAppointmentDate().toString(),
                    appointment.getAppointmentTime().toString());

        } else if ("CANCELLED".equals(status)) {

            emailService.sendCancellationEmail(
                    customer.getEmail(),
                    customer.getName(),
                    appointment.getAppointmentDate().toString(),
                    appointment.getAppointmentTime().toString(),
                    true);
        }
    }

    // SEARCH APPOINTMENTS BY CUSTOMER NAME

    public List<Appointment> searchAppointments(String name) {

        if (name == null || name.isBlank()) {
            return getAllAppointments();
        }

        return appointmentRepository.searchByCustomerName(
                name.trim());
    }

    // RESCHEDULE APPOINTMENT

    @Transactional
    public void rescheduleAppointment(
            Long appointmentId,
            Long customerId,
            LocalDate newDate,
            LocalTime newTime) {

        if (customerId == null) {
            throw new IllegalArgumentException(
                    "Customer login is required.");
        }

        Appointment appointment = getAppointmentById(appointmentId);

        if (!appointment.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException(
                    "You are not authorized to reschedule this appointment.");
        }

        if (!"PENDING".equals(appointment.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending appointments can be rescheduled.");
        }

        validateDateTime(newDate, newTime);

        if (!AVAILABLE_TIME_SLOTS.contains(newTime)) {
            throw new IllegalArgumentException(
                    "Please select a valid salon time slot.");
        }

        if (!isTimeSlotAvailable(
                newDate,
                newTime,
                appointment.getSalonService().getDurationMinutes(),
                appointmentId)) {

            throw new IllegalArgumentException(
                    "This appointment overlaps with another booking.");
        }

        LocalDate oldDate = appointment.getAppointmentDate();
        LocalTime oldTime = appointment.getAppointmentTime();

        appointment.setAppointmentDate(newDate);
        appointment.setAppointmentTime(newTime);

        appointmentRepository.save(appointment);

        Customer customer = appointment.getCustomer();

        notificationService.createNotification(
                customer,
                "Your appointment has been rescheduled from "
                + oldDate + " at " + oldTime
                + " to " + newDate + " at " + newTime + ".",
                "RESCHEDULE");

        emailService.sendRescheduleEmail(
                customer.getEmail(),
                customer.getName(),
                oldDate.toString(),
                oldTime.toString(),
                newDate.toString(),
                newTime.toString());
    }

    // GET AVAILABLE TIME SLOTS

    public List<String> getAvailableTimeSlots(
            LocalDate date,
            Long serviceId,
            Long excludeAppointmentId) {

        if (date == null) {
            throw new IllegalArgumentException(
                    "Appointment date is required.");
        }

        if (date.isBefore(LocalDate.now())) {
            return List.of();
        }

        SalonService service = getValidService(serviceId);

        Integer duration = service.getDurationMinutes();

        return AVAILABLE_TIME_SLOTS.stream()

                .filter(time ->
                        !date.equals(LocalDate.now())
                        || time.isAfter(LocalTime.now()))

                .filter(time ->
                        isTimeSlotAvailable(
                                date,
                                time,
                                duration,
                                excludeAppointmentId))

                .map(LocalTime::toString)
                .toList();
    }

    // CHECK TIME SLOT AVAILABILITY

    private boolean isTimeSlotAvailable(
            LocalDate date,
            LocalTime startTime,
            Integer durationMinutes,
            Long excludeAppointmentId) {

        if (durationMinutes == null
                || durationMinutes <= 0
                || durationMinutes > 480) {

            throw new IllegalArgumentException(
                    "Invalid service duration.");
        }

        LocalTime endTime = startTime.plusMinutes(durationMinutes);

        List<Appointment> appointments =
                appointmentRepository.findByAppointmentDate(date);

        return appointments.stream().noneMatch(existing -> {

            if ("CANCELLED".equals(existing.getStatus())
                    || "COMPLETED".equals(existing.getStatus())) {
                return false;
            }

            if (excludeAppointmentId != null
                    && existing.getId().equals(excludeAppointmentId)) {
                return false;
            }

            LocalTime existingStart = existing.getAppointmentTime();

            Integer existingDuration =
                    existing.getSalonService().getDurationMinutes();

            if (existingDuration == null
                    || existingDuration <= 0) {
                throw new IllegalStateException(
                        "Existing appointment has an invalid service duration.");
            }

            LocalTime existingEnd =
                    existingStart.plusMinutes(existingDuration);

            // Two intervals overlap when:
            // New start < Existing end
            // AND Existing start < New end

            return startTime.isBefore(existingEnd)
                    && existingStart.isBefore(endTime);
        });
    }

    // COMMON DATE AND TIME VALIDATION

    private void validateDateTime(
            LocalDate date,
            LocalTime time) {

        if (date == null || time == null) {
            throw new IllegalArgumentException(
                    "Please provide appointment date and time.");
        }

        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Please select a future date.");
        }

        if (date.equals(LocalDate.now())
                && !time.isAfter(LocalTime.now())) {

            throw new IllegalArgumentException(
                    "Please select a future time.");
        }
    }

    // VALIDATE AND FETCH SERVICE

    private SalonService getValidService(Long serviceId) {

        if (serviceId == null) {
            throw new IllegalArgumentException(
                    "Please select a salon service.");
        }

        SalonService service = salonServiceRepository.findById(serviceId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid salon service."));

        Integer duration = service.getDurationMinutes();

        if (duration == null || duration <= 0 || duration > 480) {
            throw new IllegalArgumentException(
                    "Invalid service duration.");
        }

        return service;
    }

    // UPCOMING APPOINTMENTS

    public List<Appointment> getUpcomingAppointments(Long customerId) {

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        return appointmentRepository.findByCustomerId(customerId)
                .stream()
                .filter(a ->
                        !a.getAppointmentDate().isBefore(today))
                .filter(a ->
                        "PENDING".equals(a.getStatus())
                        || "CONFIRMED".equals(a.getStatus()))
                .filter(a ->
                        !a.getAppointmentDate().equals(today)
                        || a.getAppointmentTime().isAfter(now))
                .sorted(
                        Comparator.comparing(Appointment::getAppointmentDate)
                        .thenComparing(Appointment::getAppointmentTime))
                .toList();
    }

    // COMPLETED APPOINTMENTS

    public List<Appointment> getCompletedAppointments(Long customerId) {

        return appointmentRepository.findByCustomerId(customerId)
                .stream()
                .filter(a -> "COMPLETED".equals(a.getStatus()))
                .sorted(
                        Comparator.comparing(Appointment::getAppointmentDate)
                        .thenComparing(Appointment::getAppointmentTime)
                        .reversed())
                .toList();
    }

    // CANCELLED APPOINTMENTS

    public List<Appointment> getCancelledAppointments(Long customerId) {

        return appointmentRepository.findByCustomerId(customerId)
                .stream()
                .filter(a -> "CANCELLED".equals(a.getStatus()))
                .sorted(
                        Comparator.comparing(Appointment::getAppointmentDate)
                        .thenComparing(Appointment::getAppointmentTime)
                        .reversed())
                .toList();
    }

    // PAST UNRESOLVED APPOINTMENTS

    public List<Appointment> getPastUnresolvedAppointments(Long customerId) {

        LocalDate today = LocalDate.now();

        return appointmentRepository.findByCustomerId(customerId)
                .stream()
                .filter(a ->
                        a.getAppointmentDate().isBefore(today)
                        || (a.getAppointmentDate().equals(today)
                        && a.getAppointmentTime().isBefore(LocalTime.now())))
                .filter(a ->
                        "PENDING".equals(a.getStatus())
                        || "CONFIRMED".equals(a.getStatus()))
                .sorted(
                        Comparator.comparing(Appointment::getAppointmentDate)
                        .thenComparing(Appointment::getAppointmentTime)
                        .reversed())
                .toList();
    }
}
