package com.devtiro.blog.util;

import com.devtiro.blog.entity.AdminUser;
import com.devtiro.blog.enums.UserRole;
import com.devtiro.blog.repository.AdminUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminInitializer implements ApplicationRunner {

    private final AdminUserRepository admins;
    private final PasswordEncoder passwordEncoder;
    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(AdminUserRepository admins,
                            PasswordEncoder passwordEncoder,
                            @Value("${EDUCORE_ADMIN_NAME:System Administrator}") String adminName,
                            @Value("${EDUCORE_ADMIN_EMAIL:admin@gmail.com}") String adminEmail,
                            @Value("${EDUCORE_ADMIN_PASSWORD}") String adminPassword) {
        this.admins = admins;
        this.passwordEncoder = passwordEncoder;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (admins.findByEmailIgnoreCase(adminEmail).isPresent()) {
            return;
        }

        AdminUser admin = new AdminUser();
        admin.setName(adminName);
        admin.setEmail(adminEmail);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(UserRole.SUPER_ADMIN);
        admin.setActive(true);
        admins.save(admin);
    }
}
