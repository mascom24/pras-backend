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

    private static final String DEFAULT_EMAIL =
            "www.solidy789@gmail.com";

    private static final String DEFAULT_PASSWORD =
            "Admin@@123";

    private final AdminRepository adminRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        Admin admin = adminRepository
                .findByEmail(DEFAULT_EMAIL)
                .orElse(null);

        if (admin == null) {

            admin = Admin.builder()
                    .fullName("System Administrator")
                    .email(DEFAULT_EMAIL)
                    .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                    .role(AdminRole.SUPER_ADMIN)
                    .status(Status.ACTIVE)
                    .build();

            adminRepository.save(admin);

            LOGGER.info("========================================");
            LOGGER.info("Default Super Admin created.");
            LOGGER.info("Email    : {}", DEFAULT_EMAIL);
            LOGGER.info("Password : {}", DEFAULT_PASSWORD);
            LOGGER.info("========================================");

            return;
        }

        // Development only
        // Uncomment only when you intentionally want to reset the password.

        /*
        admin.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        adminRepository.save(admin);

        LOGGER.info("Default Super Admin password has been reset.");
        */

        LOGGER.info("Super Admin already exists.");

    }

}