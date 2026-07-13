package com.pras.api.config;

import com.pras.api.auth.entity.Admin;
import com.pras.api.auth.repository.AdminRepository;
import com.pras.api.enums.AdminRole;
import com.pras.api.enums.Status;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AdminInitializer.class);

    private final AdminRepository adminRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (adminRepository.count() > 0) {
            return;
        }

        Admin admin = Admin.builder()
                .fullName("System Administrator")
                .email("www.solidy789@gmail.com")
                .password(passwordEncoder.encode("Admin@@123"))
                .role(AdminRole.SUPER_ADMIN)
                .status(Status.ACTIVE)
                .build();

        adminRepository.save(admin);

        LOGGER.info("========================================");
        LOGGER.info("Default Super Admin created successfully.");
        LOGGER.info("Email    : www.solidy789@gmail.com");
        LOGGER.info("Password : Admin@@123");
        LOGGER.info("========================================");
    }
}