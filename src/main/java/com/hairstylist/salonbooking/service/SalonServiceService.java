
package com.hairstylist.salonbooking.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hairstylist.salonbooking.entity.SalonService;
import com.hairstylist.salonbooking.repository.AppointmentRepository;
import com.hairstylist.salonbooking.repository.SalonServiceRepository;

@Service
public class SalonServiceService {

    private final SalonServiceRepository salonServiceRepository;
    private final AppointmentRepository appointmentRepository;

    public SalonServiceService(
            SalonServiceRepository salonServiceRepository,
            AppointmentRepository appointmentRepository) {

        this.salonServiceRepository = salonServiceRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public List<SalonService> getAllServices() {
        return salonServiceRepository.findAll();
    }

    @Transactional
    public void addService(
            String name,
            String description,
            BigDecimal price,
            Integer duration) {

        validateService(name, description, price, duration);

        String cleanedName = name.trim();

        if (salonServiceRepository.existsByNameIgnoreCase(cleanedName)) {
            throw new IllegalArgumentException(
                    "A service with this name already exists.");
        }

        SalonService service = new SalonService();

        service.setName(cleanedName);
        service.setDescription(description.trim());
        service.setPrice(price);
        service.setDurationMinutes(duration);

        salonServiceRepository.save(service);
    }

    public SalonService getServiceById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Service ID is required.");
        }

        return salonServiceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Service not found."));
    }

    @Transactional
    public SalonService updateService(
            Long id,
            String name,
            String description,
            BigDecimal price,
            Integer duration) {

        SalonService service = getServiceById(id);

        validateService(name, description, price, duration);

        String cleanedName = name.trim();

        if (salonServiceRepository
                .existsByNameIgnoreCaseAndIdNot(cleanedName, id)) {

            throw new IllegalArgumentException(
                    "Another service with this name already exists.");
        }

        service.setName(cleanedName);
        service.setDescription(description.trim());
        service.setPrice(price);
        service.setDurationMinutes(duration);

        return salonServiceRepository.save(service);
    }

    @Transactional
    public void deleteService(Long id) {

        SalonService service = getServiceById(id);

        if (appointmentRepository.existsBySalonServiceId(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete this service because appointments "
                    + "are associated with it.");
        }

        salonServiceRepository.delete(service);
    }

    private void validateService(
            String name,
            String description,
            BigDecimal price,
            Integer duration) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Service name is required.");
        }

        if (name.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Service name cannot exceed 100 characters.");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Service description is required.");
        }

        if (description.trim().length() > 1000) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 1000 characters.");
        }

        if (price == null
                || price.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Service price must be greater than zero.");
        }

        if (duration == null || duration <= 0 || duration > 480) {
            throw new IllegalArgumentException(
                    "Service duration must be between 1 and 480 minutes.");
        }
    }
}
