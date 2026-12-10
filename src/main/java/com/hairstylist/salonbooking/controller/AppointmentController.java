package com.hairstylist.salonbooking.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.AppointmentService;
import com.hairstylist.salonbooking.service.SalonServiceService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final SalonServiceService salonServiceService;

    public AppointmentController(
            AppointmentService appointmentService,
            SalonServiceService salonServiceService) {

        this.appointmentService = appointmentService;
        this.salonServiceService = salonServiceService;
    }

    @GetMapping("/booking")
    public String showBookingPage(Model model) {

        model.addAttribute("services",
                salonServiceService.getAllServices());

        model.addAttribute("today", LocalDate.now());

        return "booking";
    }

    @PostMapping("/booking")
    public String bookAppointment(
            @RequestParam Long serviceId,
            @RequestParam LocalDate appointmentDate,
            @RequestParam LocalTime appointmentTime,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Customer customer =
                (Customer) session.getAttribute("loggedInCustomer");

        try {
            appointmentService.bookAppointment(
                    customer,
                    serviceId,
                    appointmentDate,
                    appointmentTime);

            redirectAttributes.addFlashAttribute(
                    "success", "Appointment booked successfully!");

            return "redirect:/my-appointments";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/booking";
        }
    }

    @GetMapping("/my-appointments")
	public String myAppointments(HttpSession session, Model model) {
	
	    Customer customer =
	            (Customer) session.getAttribute("loggedInCustomer");
	
	    Long customerId = customer.getId();
	
	    model.addAttribute("upcomingAppointments",
	            appointmentService.getUpcomingAppointments(customerId));
	
	    model.addAttribute("completedAppointments",
	            appointmentService.getCompletedAppointments(customerId));
	
	    model.addAttribute("cancelledAppointments",
	            appointmentService.getCancelledAppointments(customerId));
	
	    model.addAttribute("pastUnresolvedAppointments",
	            appointmentService.getPastUnresolvedAppointments(customerId));
	
	    return "my-appointments";
	}

    
    @PostMapping("/appointments/cancel/{id}")
    public String cancelAppointment(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Customer customer =
                (Customer) session.getAttribute("loggedInCustomer");

        try {
            appointmentService.cancelAppointment(id, customer.getId());

            redirectAttributes.addFlashAttribute(
                    "success", "Appointment cancelled successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/my-appointments";
    }
    
    
 // Open Reschedule Appointment Page
    @GetMapping("/appointments/reschedule/{id}")
    public String showReschedulePage(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Customer customer =
                (Customer) session.getAttribute("loggedInCustomer");

        try {
            var appointment = appointmentService.getAppointmentById(id);

            if (!appointment.getCustomer().getId().equals(customer.getId())) {
                throw new IllegalArgumentException(
                        "You are not authorized to reschedule this appointment.");
            }

            if (!"PENDING".equals(appointment.getStatus())) {
                throw new IllegalArgumentException(
                        "Only pending appointments can be rescheduled.");
            }

            model.addAttribute("appointment", appointment);
            model.addAttribute("today", LocalDate.now());

            return "reschedule-appointment";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/my-appointments";
        }
    }

    // Save Rescheduled Appointment
    @PostMapping("/appointments/reschedule/{id}")
    public String rescheduleAppointment(
            @PathVariable Long id,
            @RequestParam LocalDate appointmentDate,
            @RequestParam LocalTime appointmentTime,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Customer customer =
                (Customer) session.getAttribute("loggedInCustomer");

        try {
            appointmentService.rescheduleAppointment(
                    id,
                    customer.getId(),
                    appointmentDate,
                    appointmentTime);

            redirectAttributes.addFlashAttribute(
                    "success", "Appointment rescheduled successfully!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/appointments/reschedule/" + id;
        }

        return "redirect:/my-appointments";
    }
    
    @GetMapping("/booking/available-slots")
    @ResponseBody
    public List<String> getAvailableSlots(
            @RequestParam LocalDate date,
            @RequestParam Long serviceId,
            @RequestParam(required = false) Long excludeAppointmentId) {

        return appointmentService.getAvailableTimeSlots(
                date,
                serviceId,
                excludeAppointmentId);
    }
    
    @PostMapping("/admin/appointments/complete/{id}")
    public String completeAppointment(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            appointmentService.updateAppointmentStatus(id, "COMPLETED");

            redirectAttributes.addFlashAttribute(
                    "success", "Appointment marked as completed!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin";
    }
}