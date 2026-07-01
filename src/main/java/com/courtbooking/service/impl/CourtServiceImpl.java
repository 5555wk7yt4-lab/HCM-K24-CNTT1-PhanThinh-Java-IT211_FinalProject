package com.courtbooking.service.impl;

import com.courtbooking.dto.request.CourtCreateRequest;
import com.courtbooking.dto.request.CourtUpdateRequest;
import com.courtbooking.dto.request.TimeSlotRequest;
import com.courtbooking.dto.response.CourtResponse;
import com.courtbooking.dto.response.PageResponse;
import com.courtbooking.dto.response.UploadResponse;
import com.courtbooking.entity.Court;
import com.courtbooking.entity.CourtImage;
import com.courtbooking.entity.CourtStatus;
import com.courtbooking.entity.TimeSlot;
import com.courtbooking.exception.ResourceNotFoundException;
import com.courtbooking.mapper.CourtMapper;
import com.courtbooking.mapper.PageMapper;
import com.courtbooking.repository.CourtImageRepository;
import com.courtbooking.repository.CourtRepository;
import com.courtbooking.service.CourtService;
import com.courtbooking.service.UploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourtServiceImpl implements CourtService {

    private final CourtRepository courtRepository;
    private final CourtImageRepository courtImageRepository;
    private final CourtMapper courtMapper;
    private final PageMapper pageMapper;
    private final UploadService uploadService;

    @Override
    @Transactional
    public CourtResponse createCourt(CourtCreateRequest request) {
        Court court = Court.builder()
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .pricePerHour(request.getPricePerHour())
                .status(request.getStatus() != null ? request.getStatus() : CourtStatus.ACTIVE)
                .build();

        if (request.getTimeSlots() != null && !request.getTimeSlots().isEmpty()) {
            List<TimeSlot> timeSlots = request.getTimeSlots().stream()
                    .map(slotRequest -> buildTimeSlot(court, slotRequest))
                    .collect(Collectors.toList());
            court.setTimeSlots(timeSlots);
        }

        return courtMapper.toResponse(courtRepository.save(court));
    }

    @Override
    @Transactional(readOnly = true)
    public CourtResponse getCourtById(Long id) {
        Court court = courtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Court not found with id: " + id));
        return courtMapper.toResponse(court);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CourtResponse> searchCourts(String keyword, CourtStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Court> courtPage = courtRepository.searchCourts(keyword, status, pageable);
        return pageMapper.toPageResponse(courtPage, courtMapper::toResponse);
    }

    @Override
    @Transactional
    public CourtResponse updateCourt(Long id, CourtUpdateRequest request) {
        Court court = courtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Court not found with id: " + id));

        if (request.getName() != null) {
            court.setName(request.getName());
        }
        if (request.getDescription() != null) {
            court.setDescription(request.getDescription());
        }
        if (request.getAddress() != null) {
            court.setAddress(request.getAddress());
        }
        if (request.getPricePerHour() != null) {
            court.setPricePerHour(request.getPricePerHour());
        }
        if (request.getStatus() != null) {
            court.setStatus(request.getStatus());
        }

        return courtMapper.toResponse(courtRepository.save(court));
    }

    @Override
    @Transactional
    public void deleteCourt(Long id) {
        Court court = courtRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Court not found with id: " + id));
        courtRepository.delete(court);
    }

    @Override
    @Transactional
    public CourtResponse addCourtImage(Long courtId, MultipartFile file, boolean isPrimary) {
        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new ResourceNotFoundException("Court not found with id: " + courtId));

        UploadResponse uploadResponse = uploadService.uploadImage(file);
        int sortOrder = court.getImages() == null ? 0 : court.getImages().size();

        if (isPrimary && court.getImages() != null) {
            court.getImages().stream()
                    .filter(CourtImage::getIsPrimary)
                    .forEach(image -> image.setIsPrimary(false));
        }

        CourtImage courtImage = CourtImage.builder()
                .court(court)
                .imageUrl(uploadResponse.getUrl())
                .isPrimary(isPrimary)
                .sortOrder(sortOrder)
                .build();

        court.getImages().add(courtImage);
        return courtMapper.toResponse(courtRepository.save(court));
    }

    @Override
    @Transactional
    public void deleteCourtImage(Long courtId, Long imageId) {
        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new ResourceNotFoundException("Court not found with id: " + courtId));

        CourtImage image = courtImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Court image not found with id: " + imageId));

        if (!image.getCourt().getId().equals(courtId)) {
            throw new ResourceNotFoundException("Image does not belong to this court");
        }

        court.getImages().remove(image);
        courtRepository.save(court);
    }

    private TimeSlot buildTimeSlot(Court court, TimeSlotRequest slotRequest) {
        return TimeSlot.builder()
                .court(court)
                .startTime(slotRequest.getStartTime())
                .endTime(slotRequest.getEndTime())
                .available(true)
                .build();
    }
}
