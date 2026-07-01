package com.courtbooking.mapper;

import com.courtbooking.dto.response.*;
import com.courtbooking.entity.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CourtMapper {

    public CourtImageResponse toImageResponse(CourtImage image) {
        if (image == null) {
            return null;
        }
        return CourtImageResponse.builder()
                .id(image.getId())
                .imageUrl(image.getImageUrl())
                .isPrimary(image.getIsPrimary())
                .sortOrder(image.getSortOrder())
                .createdAt(image.getCreatedAt())
                .build();
    }

    public TimeSlotResponse toTimeSlotResponse(TimeSlot timeSlot) {
        if (timeSlot == null) {
            return null;
        }
        return TimeSlotResponse.builder()
                .id(timeSlot.getId())
                .startTime(timeSlot.getStartTime())
                .endTime(timeSlot.getEndTime())
                .available(timeSlot.getAvailable())
                .build();
    }

    public CourtResponse toResponse(Court court) {
        if (court == null) {
            return null;
        }
        List<CourtImageResponse> images = court.getImages() == null
                ? Collections.emptyList()
                : court.getImages().stream()
                        .map(this::toImageResponse)
                        .collect(Collectors.toList());

        List<TimeSlotResponse> timeSlots = court.getTimeSlots() == null
                ? Collections.emptyList()
                : court.getTimeSlots().stream()
                        .map(this::toTimeSlotResponse)
                        .collect(Collectors.toList());

        return CourtResponse.builder()
                .id(court.getId())
                .name(court.getName())
                .description(court.getDescription())
                .address(court.getAddress())
                .pricePerHour(court.getPricePerHour())
                .status(court.getStatus())
                .images(images)
                .timeSlots(timeSlots)
                .createdAt(court.getCreatedAt())
                .updatedAt(court.getUpdatedAt())
                .build();
    }

    public List<CourtResponse> toResponseList(List<Court> courts) {
        return courts.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
