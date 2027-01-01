package com.devtiro.blog.service.impl;

import com.devtiro.blog.dto.admin.AdminUserRequest;
import com.devtiro.blog.dto.admin.AdminUserResponse;
import com.devtiro.blog.dto.admin.ChangePasswordRequest;
import com.devtiro.blog.entity.AdminUser;
import com.devtiro.blog.repository.AdminUserRepository;
import com.devtiro.blog.service.AdminUserService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdminUserServiceImpl implements AdminUserService {
    private final AdminUserRepository admins;
    private final PasswordEncoder passwordEncoder;
    private final ServiceMapper mapper;

    public AdminUserServiceImpl(AdminUserRepository admins, PasswordEncoder passwordEncoder, ServiceMapper mapper) {
        this.admins = admins;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AdminUserResponse create(AdminUserRequest request) {
        if (request.password() == null || request.password().isBlank())
            throw new IllegalArgumentException("Password is required when creating an admin user");
        ensureEmailAvailable(request.email(), null);
        AdminUser admin = new AdminUser();
        admin.setName(request.name()); admin.setEmail(request.email());
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setRole(request.role()); admin.setActive(request.active());
        return mapper.admin(admins.save(admin));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AdminUserResponse update(Long id, AdminUserRequest request) {
        AdminUser admin = find(id);
        ensureEmailAvailable(request.email(), id);
        admin.setName(request.name()); admin.setEmail(request.email());
        if (request.password() != null && !request.password().isBlank())
            admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setRole(request.role()); admin.setActive(request.active());
        return mapper.admin(admins.save(admin));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Transactional(readOnly = true)
    public AdminUserResponse getById(Long id) {
        return mapper.admin(find(id));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Transactional(readOnly = true)
    public Page<AdminUserResponse> getAll(Pageable pageable) {
        return admins.findAll(pageable).map(mapper::admin);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AdminUserResponse currentAdmin))
            throw new AccessDeniedException("Authenticated administrator is required");
        AdminUser admin = find(currentAdmin.id());
        if (!passwordEncoder.matches(request.currentPassword(), admin.getPasswordHash()))
            throw new org.springframework.security.authentication.BadCredentialsException("Current password is incorrect");
        admin.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    @Override
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void deactivate(Long id) {
        find(id).setActive(false);
    }

    private AdminUser find(Long id) {
        return admins.findById(id).orElseThrow(() -> new EntityNotFoundException("Admin user not found: " + id));
    }

    private void ensureEmailAvailable(String email, Long id) {
        admins.findByEmailIgnoreCase(email).filter(a -> !a.getId().equals(id))
                .ifPresent(a -> { throw new IllegalArgumentException("Admin email already exists"); });
    }
}
