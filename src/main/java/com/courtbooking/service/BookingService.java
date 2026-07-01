package com.courtbooking.service;

import com.courtbooking.dto.request.BookingCreateRequest;
import com.courtbooking.dto.request.BookingRejectRequest;
import com.courtbooking.dto.response.BookingResponse;
import com.courtbooking.dto.response.PageResponse;
import com.courtbooking.entity.BookingStatus;

public interface BookingService {

    BookingResponse createBooking(String username, BookingCreateRequest request);

    PageResponse<BookingResponse> getMyBookings(String username, int page, int size);

    BookingResponse getBookingById(Long id);

    PageResponse<BookingResponse> getAllBookings(BookingStatus status, int page, int size);

    BookingResponse confirmBooking(Long id);

    BookingResponse rejectBooking(Long id, BookingRejectRequest request);

    BookingResponse cancelBooking(String username, Long id);
}
