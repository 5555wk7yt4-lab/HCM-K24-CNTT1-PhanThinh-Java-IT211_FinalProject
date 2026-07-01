package com.courtbooking.repository;

import com.courtbooking.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Page<Booking> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    Page<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status, Pageable pageable);

    Page<Booking> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE b.court = :court AND b.timeSlot = :timeSlot " +
            "AND b.bookingDate = :bookingDate AND b.status IN ('PENDING', 'CONFIRMED')")
    Optional<Booking> findActiveBooking(@Param("court") Court court,
                                        @Param("timeSlot") TimeSlot timeSlot,
                                        @Param("bookingDate") LocalDate bookingDate);

    @Query("SELECT b FROM Booking b WHERE " +
            "(:status IS NULL OR b.status = :status) AND " +
            "(:userId IS NULL OR b.user.id = :userId)")
    Page<Booking> searchBookings(@Param("status") BookingStatus status,
                                 @Param("userId") Long userId,
                                 Pageable pageable);
}
