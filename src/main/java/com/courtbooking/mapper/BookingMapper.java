package com.courtbooking.mapper;

import com.courtbooking.dto.response.BookingResponse;
import com.courtbooking.dto.response.TimeSlotResponse;
import com.courtbooking.entity.Booking;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class BookingMapper {

    private final CourtMapper courtMapper;

    public BookingMapper(CourtMapper courtMapper) {
        this.courtMapper = courtMapper;
    }

    public BookingResponse toResponse(Booking booking) {
        if (booking == null) {
            return null;
        }
        TimeSlotResponse timeSlotResponse = courtMapper.toTimeSlotResponse(booking.getTimeSlot());
        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUser().getId())
                .username(booking.getUser().getUsername())
                .courtId(booking.getCourt().getId())
                .courtName(booking.getCourt().getName())
                .timeSlotId(booking.getTimeSlot().getId())
                .timeSlot(timeSlotResponse)
                .bookingDate(booking.getBookingDate())
                .status(booking.getStatus())
                .totalPrice(booking.getTotalPrice())
                .notes(booking.getNotes())
                .rejectReason(booking.getRejectReason())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }

    public List<BookingResponse> toResponseList(List<Booking> bookings) {
        return bookings.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
