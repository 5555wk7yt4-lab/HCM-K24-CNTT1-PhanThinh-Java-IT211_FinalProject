package com.courtbooking.service.impl;

import com.courtbooking.dto.request.BookingCreateRequest;
import com.courtbooking.dto.request.BookingRejectRequest;
import com.courtbooking.dto.response.BookingResponse;
import com.courtbooking.dto.response.PageResponse;
import com.courtbooking.entity.*;
import com.courtbooking.exception.ConflictException;
import com.courtbooking.exception.ForbiddenException;
import com.courtbooking.exception.ResourceNotFoundException;
import com.courtbooking.mapper.BookingMapper;
import com.courtbooking.mapper.PageMapper;
import com.courtbooking.repository.BookingRepository;
import com.courtbooking.repository.CourtRepository;
import com.courtbooking.repository.TimeSlotRepository;
import com.courtbooking.repository.UserRepository;
import com.courtbooking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final CourtRepository courtRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final BookingMapper bookingMapper;
    private final PageMapper pageMapper;

    @Override
    @Transactional
    public BookingResponse createBooking(String username, BookingCreateRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Court court = courtRepository.findById(request.getCourtId())
                .orElseThrow(() -> new ResourceNotFoundException("Court not found with id: " + request.getCourtId()));

        if (court.getStatus() != CourtStatus.ACTIVE) {
            throw new ConflictException("Court is not available for booking");
        }

        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Time slot not found with id: " + request.getTimeSlotId()));

        if (!timeSlot.getCourt().getId().equals(court.getId())) {
            throw new ConflictException("Time slot does not belong to this court");
        }

        if (!timeSlot.getAvailable()) {
            throw new ConflictException("Time slot is not available");
        }

        bookingRepository.findActiveBooking(court, timeSlot, request.getBookingDate())
                .ifPresent(existing -> {
                    throw new ConflictException("This time slot is already booked for the selected date");
                });

        BigDecimal totalPrice = calculateTotalPrice(court.getPricePerHour(), timeSlot);

        Booking booking = Booking.builder()
                .user(user)
                .court(court)
                .timeSlot(timeSlot)
                .bookingDate(request.getBookingDate())
                .status(BookingStatus.PENDING)
                .totalPrice(totalPrice)
                .notes(request.getNotes())
                .build();

        return bookingMapper.toResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getMyBookings(String username, int page, int size) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Booking> bookingPage = bookingRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        return pageMapper.toPageResponse(bookingPage, bookingMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        return bookingMapper.toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getAllBookings(BookingStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Booking> bookingPage = status == null
                ? bookingRepository.findAllByOrderByCreatedAtDesc(pageable)
                : bookingRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        return pageMapper.toPageResponse(bookingPage, bookingMapper::toResponse);
    }

    @Override
    @Transactional
    public BookingResponse confirmBooking(Long id) {
        Booking booking = getPendingBooking(id);
        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingMapper.toResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponse rejectBooking(Long id, BookingRejectRequest request) {
        Booking booking = getPendingBooking(id);
        booking.setStatus(BookingStatus.REJECTED);
        booking.setRejectReason(request.getRejectReason());
        return bookingMapper.toResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(String username, Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (!booking.getUser().getUsername().equals(username)) {
            throw new ForbiddenException("You can only cancel your own bookings");
        }

        if (booking.getStatus() == BookingStatus.REJECTED || booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ConflictException("Booking cannot be cancelled in current status");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return bookingMapper.toResponse(bookingRepository.save(booking));
    }

    private Booking getPendingBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ConflictException("Only pending bookings can be processed");
        }
        return booking;
    }

    private BigDecimal calculateTotalPrice(BigDecimal pricePerHour, TimeSlot timeSlot) {
        LocalTime start = timeSlot.getStartTime();
        LocalTime end = timeSlot.getEndTime();
        long minutes = Duration.between(start, end).toMinutes();
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, java.math.RoundingMode.HALF_UP);
        return pricePerHour.multiply(hours);
    }
}
