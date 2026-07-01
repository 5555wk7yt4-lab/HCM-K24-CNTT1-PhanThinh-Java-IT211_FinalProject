package com.courtbooking.controller.customer;

import com.courtbooking.dto.request.BookingCreateRequest;
import com.courtbooking.dto.response.ApiResponse;
import com.courtbooking.dto.response.BookingResponse;
import com.courtbooking.dto.response.CourtResponse;
import com.courtbooking.dto.response.PageResponse;
import com.courtbooking.entity.CourtStatus;
import com.courtbooking.service.BookingService;
import com.courtbooking.service.CourtService;
import com.courtbooking.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CourtService courtService;
    private final BookingService bookingService;

    @GetMapping("/courts/{id}")
    public ResponseEntity<ApiResponse<CourtResponse>> getCourtById(@PathVariable Long id) {
        CourtResponse response = courtService.getCourtById(id);
        return ResponseEntity.ok(ApiResponse.success("Court retrieved successfully", response));
    }

    @GetMapping("/courts")
    public ResponseEntity<ApiResponse<PageResponse<CourtResponse>>> searchCourts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) CourtStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<CourtResponse> response = courtService.searchCourts(keyword, status, page, size);
        return ResponseEntity.ok(ApiResponse.success("Courts retrieved successfully", response));
    }

    @PostMapping("/bookings")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingCreateRequest request) {
        BookingResponse response = bookingService.createBooking(SecurityUtils.getCurrentUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created successfully", response));
    }

    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> getMyBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<BookingResponse> response = bookingService.getMyBookings(
                SecurityUtils.getCurrentUsername(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Bookings retrieved successfully", response));
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(@PathVariable Long id) {
        BookingResponse response = bookingService.getBookingById(id);
        return ResponseEntity.ok(ApiResponse.success("Booking retrieved successfully", response));
    }

    @PutMapping("/bookings/{id}/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(@PathVariable Long id) {
        BookingResponse response = bookingService.cancelBooking(SecurityUtils.getCurrentUsername(), id);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully", response));
    }
}
