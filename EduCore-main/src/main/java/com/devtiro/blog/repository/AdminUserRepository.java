package com.devtiro.blog.repository;

import com.devtiro.blog.entity.AdminUser;
import com.devtiro.blog.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByEmailIgnoreCase(String email);

    List<AdminUser> findByRoleAndActiveTrue(UserRole role);
}
