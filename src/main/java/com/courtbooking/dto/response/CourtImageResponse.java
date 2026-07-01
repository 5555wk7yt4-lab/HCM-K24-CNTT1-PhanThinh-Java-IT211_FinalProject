package com.courtbooking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourtImageResponse {

    private Long id;
    private String imageUrl;
    private Boolean isPrimary;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
