
package com.hairstylist.salonbooking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

import com.hairstylist.salonbooking.entity.SalonService;

public interface SalonServiceRepository
        extends JpaRepository<SalonService, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SalonService s ORDER BY s.id")
    List<SalonService> lockAllServicesForBooking();
}
