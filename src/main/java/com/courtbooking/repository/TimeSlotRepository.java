package com.courtbooking.repository;

import com.courtbooking.entity.Court;
import com.courtbooking.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    List<TimeSlot> findByCourtAndAvailableTrue(Court court);

    List<TimeSlot> findByCourt(Court court);
}
