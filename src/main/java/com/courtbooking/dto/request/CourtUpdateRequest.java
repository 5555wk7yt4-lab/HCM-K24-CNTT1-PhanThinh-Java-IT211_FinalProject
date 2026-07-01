package com.courtbooking.dto.request;

import com.courtbooking.entity.CourtStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourtUpdateRequest {

    @Size(max = 100)
    private String name;

    private String description;

    @Size(max = 255)
    private String address;

    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal pricePerHour;

    private CourtStatus status;
}
