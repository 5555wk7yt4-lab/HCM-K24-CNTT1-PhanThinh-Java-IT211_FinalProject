package com.courtbooking.service;

import com.courtbooking.dto.request.CourtCreateRequest;
import com.courtbooking.dto.request.CourtUpdateRequest;
import com.courtbooking.dto.response.CourtResponse;
import com.courtbooking.dto.response.PageResponse;
import com.courtbooking.entity.CourtStatus;
import org.springframework.web.multipart.MultipartFile;

public interface CourtService {

    CourtResponse createCourt(CourtCreateRequest request);

    CourtResponse getCourtById(Long id);

    PageResponse<CourtResponse> searchCourts(String keyword, CourtStatus status, int page, int size);

    CourtResponse updateCourt(Long id, CourtUpdateRequest request);

    void deleteCourt(Long id);

    CourtResponse addCourtImage(Long courtId, MultipartFile file, boolean isPrimary);

    void deleteCourtImage(Long courtId, Long imageId);
}
