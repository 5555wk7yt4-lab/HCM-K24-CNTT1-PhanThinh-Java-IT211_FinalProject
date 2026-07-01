package com.courtbooking.dto.response;

import com.courtbooking.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {

    private Long id;
    private Long userId;
    private String username;
    private Long courtId;
    private String courtName;
    private Long timeSlotId;
    private TimeSlotResponse timeSlot;
    private LocalDate bookingDate;
    private BookingStatus status;
    private BigDecimal totalPrice;
    private String notes;
    private String rejectReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
