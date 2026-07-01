package com.courtbooking.controller.manager;

import com.courtbooking.dto.request.BookingRejectRequest;
import com.courtbooking.dto.request.CourtCreateRequest;
import com.courtbooking.dto.request.CourtUpdateRequest;
import com.courtbooking.dto.response.ApiResponse;
import com.courtbooking.dto.response.BookingResponse;
import com.courtbooking.dto.response.CourtResponse;
import com.courtbooking.dto.response.PageResponse;
import com.courtbooking.entity.BookingStatus;
import com.courtbooking.entity.CourtStatus;
import com.courtbooking.service.BookingService;
import com.courtbooking.service.CourtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/manager")
@RequiredArgsConstructor
public class ManagerCourtController {

    private final CourtService courtService;
    private final BookingService bookingService;

    @PostMapping("/courts")
    public ResponseEntity<ApiResponse<CourtResponse>> createCourt(@Valid @RequestBody CourtCreateRequest request) {
        CourtResponse response = courtService.createCourt(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Court created successfully", response));
    }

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

    @PutMapping("/courts/{id}")
    public ResponseEntity<ApiResponse<CourtResponse>> updateCourt(
            @PathVariable Long id,
            @Valid @RequestBody CourtUpdateRequest request) {
        CourtResponse response = courtService.updateCourt(id, request);
        return ResponseEntity.ok(ApiResponse.success("Court updated successfully", response));
    }

    @DeleteMapping("/courts/{id}")
    public ResponseEntity<Void> deleteCourt(@PathVariable Long id) {
        courtService.deleteCourt(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/courts/{courtId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CourtResponse>> addCourtImage(
            @PathVariable Long courtId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "false") boolean isPrimary) {
        CourtResponse response = courtService.addCourtImage(courtId, file, isPrimary);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Court image uploaded successfully", response));
    }

    @DeleteMapping("/courts/{courtId}/images/{imageId}")
    public ResponseEntity<Void> deleteCourtImage(
            @PathVariable Long courtId,
            @PathVariable Long imageId) {
        courtService.deleteCourtImage(courtId, imageId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<PageResponse<BookingResponse>>> getAllBookings(
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<BookingResponse> response = bookingService.getAllBookings(status, page, size);
        return ResponseEntity.ok(ApiResponse.success("Bookings retrieved successfully", response));
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(@PathVariable Long id) {
        BookingResponse response = bookingService.getBookingById(id);
        return ResponseEntity.ok(ApiResponse.success("Booking retrieved successfully", response));
    }

    @PutMapping("/bookings/{id}/confirm")
    public ResponseEntity<ApiResponse<BookingResponse>> confirmBooking(@PathVariable Long id) {
        BookingResponse response = bookingService.confirmBooking(id);
        return ResponseEntity.ok(ApiResponse.success("Booking confirmed successfully", response));
    }

    @PutMapping("/bookings/{id}/reject")
    public ResponseEntity<ApiResponse<BookingResponse>> rejectBooking(
            @PathVariable Long id,
            @Valid @RequestBody BookingRejectRequest request) {
        BookingResponse response = bookingService.rejectBooking(id, request);
        return ResponseEntity.ok(ApiResponse.success("Booking rejected successfully", response));
    }
}
