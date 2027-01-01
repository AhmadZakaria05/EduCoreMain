package com.devtiro.blog.service;

import com.devtiro.blog.dto.admin.AdminUserRequest;
import com.devtiro.blog.dto.admin.AdminUserResponse;
import com.devtiro.blog.dto.admin.ChangePasswordRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminUserService {
    AdminUserResponse create(AdminUserRequest request);
    AdminUserResponse update(Long id, AdminUserRequest request);
    AdminUserResponse getById(Long id);
    Page<AdminUserResponse> getAll(Pageable pageable);
    void changePassword(ChangePasswordRequest request);
    void deactivate(Long id);
}
