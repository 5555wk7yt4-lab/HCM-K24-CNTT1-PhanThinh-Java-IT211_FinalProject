package com.courtbooking.dto.request;

import com.courtbooking.entity.CourtStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourtCreateRequest {

    @NotBlank(message = "Court name is required")
    @Size(max = 100)
    private String name;

    private String description;

    @NotBlank(message = "Address is required")
    @Size(max = 255)
    private String address;

    @NotNull(message = "Price per hour is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal pricePerHour;

    private CourtStatus status;

    @Valid
    private List<TimeSlotRequest> timeSlots;
}
