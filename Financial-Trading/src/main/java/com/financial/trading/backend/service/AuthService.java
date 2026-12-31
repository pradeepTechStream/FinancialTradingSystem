package com.financial.trading.backend.service;


import com.financial.trading.backend.dto.AuthResponse;
import com.financial.trading.backend.dto.LoginRequest;
import com.financial.trading.backend.dto.RegisterRequest;
import com.financial.trading.backend.entity.AppUser;
import com.financial.trading.backend.entity.UserRole;
import com.financial.trading.backend.repository.UserRepository;
import com.financial.trading.backend.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }

        AppUser user = new AppUser();

        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        // Public registration always creates TRADER.
        user.setRole(UserRole.TRADER);
        user.setEnabled(true);

        AppUser savedUser = userRepository.save(user);

        UserDetails userDetails =
                org.springframework.security.core.userdetails.User
                        .withUsername(savedUser.getUsername())
                        .password(savedUser.getPassword())
                        .roles(savedUser.getRole().name())
                        .build();

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(
                token,
                "Bearer",
                savedUser.getUsername(),
                savedUser.getRole().name(),
                jwtService.getExpiration()
        );
    }

    public AuthResponse login(LoginRequest request) {

        String username = request.username().trim();
        AppUser appUser = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found: " + username)
                );

        System.out.println("Username: " + appUser.getUsername());
        System.out.println("Role: " + appUser.getRole());
        System.out.println("Enabled: " + appUser.isEnabled());

        boolean matches = passwordEncoder.matches(
                request.password(),
                appUser.getPassword()
        );

        System.out.println("Password matches: " + matches);

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                username,
                                request.password()
                        )
                );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        String token = jwtService.generateToken(userDetails);

        AppUser user = userRepository
                .findByUsername(userDetails.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("Authenticated user not found")
                );

        return new AuthResponse(
                token,
                "Bearer",
                user.getUsername(),
                user.getRole().name(),
                jwtService.getExpiration()
        );
    }
}
