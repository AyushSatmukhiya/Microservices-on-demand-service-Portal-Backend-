package com.authuser.controller;

import com.authuser.dto.LoginRequest;
import com.authuser.dto.RegisterRequest;
import com.authuser.entity.Role;
import com.authuser.entity.User;
import com.authuser.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists: " + req.getEmail());
        }

        User user = new User();
        user.setFullName(req.getFullName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setPhone(req.getPhone());
        user.setCity(req.getCity());
        user.setRole(Role.valueOf(req.getRole().toUpperCase()));
        User saved = userRepository.save(user);
       
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found with email: " + req.getEmail()));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body(Map.of(
                    "status", 401,
                    "error", "Unauthorized",
                    "message", "Invalid password"
            ));
        }

        String token = UUID.randomUUID().toString();
        user.setAuthToken(token);
        user.setTokenExpiry(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "message", "Login Success",
                "token", token,
                "expiresAt", user.getTokenExpiry(),
                "user", user
        ));
    }

    @GetMapping("/auth/validate")
    public ResponseEntity<?> validateToken(@RequestParam("token") String token) {
        User user = userRepository.findByAuthToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or expired token"));
        
        if (user.getTokenExpiry() == null || user.getTokenExpiry().isBefore(LocalDateTime.now())) {
            user.setAuthToken(null);
            user.setTokenExpiry(null);
            userRepository.save(user);
            return ResponseEntity.status(401).body(Map.of("error", "Session expired. Please login again."));
        }
        return ResponseEntity.ok(user);
    }
    
    @GetMapping("/users/{id}")
    public ResponseEntity<?>getUserById(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }
    
    
    @PostMapping("/auth/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Token missing"));
        }

        String token = authHeader.substring(7);
        User user = userRepository.findByAuthToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid or already logged out token"));

        user.setAuthToken(null);
        user.setTokenExpiry(null);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}