package com.reservas.infrastructure.config;

import com.reservas.domain.model.User;
import com.reservas.domain.model.UserRole;
import com.reservas.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class AdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@reservas.com")) {
            User admin = new User(
                    UUID.randomUUID(),
                    "admin@reservas.com",
                    passwordEncoder.encode("Admin123!"),
                    "Administrador",
                    UserRole.ADMIN
            );
            admin.setCreatedAt(Instant.now());
            admin.setUpdatedAt(Instant.now());
            userRepository.save(admin);
            log.info("Admin user created: admin@reservas.com / Admin123!");
        }

        if (!userRepository.existsByEmail("user@reservas.com")) {
            User customer = new User(
                    UUID.randomUUID(),
                    "user@reservas.com",
                    passwordEncoder.encode("User123!"),
                    "Usuario de prueba",
                    UserRole.CUSTOMER
            );
            customer.setCreatedAt(Instant.now());
            customer.setUpdatedAt(Instant.now());
            userRepository.save(customer);
            log.info("Test user created: user@reservas.com / User123!");
        }
    }
}
