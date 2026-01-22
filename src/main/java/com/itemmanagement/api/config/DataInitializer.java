package com.itemmanagement.api.config;

import com.itemmanagement.api.model.UserEntity;
import com.itemmanagement.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Development-only data initialization.
 *
 * This initializer provisions default users
 * ONLY when the 'dev' Spring profile is active.
 *
 * It must NEVER run in staging or production environments.
 */
@Configuration
@Profile("dev")
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            if (userRepository.count() == 0) {

                UserEntity admin = new UserEntity();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ROLE_ADMIN");

                UserEntity customer = new UserEntity();
                customer.setUsername("customer");
                customer.setPassword(passwordEncoder.encode("customer123"));
                customer.setRole("ROLE_CUSTOMER");

                userRepository.save(admin);
                userRepository.save(customer);
            }
        };
    }
}
