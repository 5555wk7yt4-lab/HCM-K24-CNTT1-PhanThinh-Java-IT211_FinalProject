package com.courtbooking.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingRejectRequest {

    @Size(max = 500, message = "Reject reason must not exceed 500 characters")
    private String rejectReason;
}
