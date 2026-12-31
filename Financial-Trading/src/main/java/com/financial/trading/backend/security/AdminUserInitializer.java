package com.financial.trading.backend.security;


import com.financial.trading.backend.entity.AppUser;
import com.financial.trading.backend.entity.UserRole;
import com.financial.trading.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminUserInitializer {

    @Bean
    CommandLineRunner createInitialAdmin(
            UserRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:}") String username,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password) {

        return args -> {

            // Do not create a default admin with a hardcoded password.
            if (username.isBlank() ||
                    email.isBlank() ||
                    password.isBlank()) {
                return;
            }

            if (repository.existsByUsername(username)) {
                return;
            }

            AppUser admin = new AppUser();

            admin.setUsername(username);
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRole(UserRole.ADMIN);
            admin.setEnabled(true);

            repository.save(admin);
        };
    }
}
