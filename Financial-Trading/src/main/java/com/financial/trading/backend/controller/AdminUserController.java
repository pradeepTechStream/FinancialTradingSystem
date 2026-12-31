package com.financial.trading.backend.controller;

import com.financial.trading.backend.dto.UserAdminResponse;
import com.financial.trading.backend.entity.AppUser;
import com.financial.trading.backend.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserRepository userRepository;

    public AdminUserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<UserAdminResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapResponse)
                .toList();
    }

    @PatchMapping("/{id}/enabled")
    public ResponseEntity<UserAdminResponse> updateUserStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled) {

        AppUser user = userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found: " + id
                        )
                );

        user.setEnabled(enabled);

        AppUser updatedUser = userRepository.save(user);

        return ResponseEntity.ok(mapResponse(updatedUser));
    }

    private UserAdminResponse mapResponse(AppUser user) {

        return new UserAdminResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }
}
