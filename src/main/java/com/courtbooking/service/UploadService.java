package com.courtbooking.service;

import com.courtbooking.dto.response.UploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface UploadService {

    UploadResponse uploadImage(MultipartFile file);
}
