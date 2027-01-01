package com.devtiro.blog.controller;

import com.devtiro.blog.dto.admin.AdminUserRequest;
import com.devtiro.blog.dto.admin.AdminUserResponse;
import com.devtiro.blog.dto.admin.ChangePasswordRequest;
import com.devtiro.blog.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final AdminUserService admins;

    public AdminUserController(AdminUserService admins) {
        this.admins = admins;
    }

    @GetMapping
    public Page<AdminUserResponse> getAll(Pageable pageable) {
        return admins.getAll(pageable);
    }

    @GetMapping("/{id}")
    public AdminUserResponse getById(@PathVariable Long id) {
        return admins.getById(id);
    }

    @PostMapping
    public ResponseEntity<AdminUserResponse> create(@Valid @RequestBody AdminUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(admins.create(request));
    }

    @PutMapping("/{id}")
    public AdminUserResponse update(@PathVariable Long id, @Valid @RequestBody AdminUserRequest request) {
        return admins.update(id, request);
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        admins.changePassword(request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        admins.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
