package com.courtbooking.service;

import com.courtbooking.dto.request.UserCreateRequest;
import com.courtbooking.dto.request.UserUpdateRequest;
import com.courtbooking.dto.response.PageResponse;
import com.courtbooking.dto.response.UserResponse;
import com.courtbooking.entity.Role;

public interface UserService {

    UserResponse createUser(UserCreateRequest request);

    UserResponse getUserById(Long id);

    PageResponse<UserResponse> searchUsers(String keyword, Role role, int page, int size);

    UserResponse updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);
}
