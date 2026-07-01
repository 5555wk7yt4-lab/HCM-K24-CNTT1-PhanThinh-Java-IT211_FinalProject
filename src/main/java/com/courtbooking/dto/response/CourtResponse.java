package com.courtbooking.dto.response;

import com.courtbooking.entity.CourtStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourtResponse {

    private Long id;
    private String name;
    private String description;
    private String address;
    private BigDecimal pricePerHour;
    private CourtStatus status;
    private List<CourtImageResponse> images;
    private List<TimeSlotResponse> timeSlots;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
