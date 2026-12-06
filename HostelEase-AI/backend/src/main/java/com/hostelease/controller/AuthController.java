package com.hostelease.controller;

import com.hostelease.dto.Dtos.*;
import com.hostelease.entity.User;
import com.hostelease.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register") public AuthResponse register(@Valid @RequestBody RegisterRequest r) { return auth.register(r); }
    @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest r) { return auth.login(r); }
    @GetMapping("/me") public UserDto me(@AuthenticationPrincipal User u) { return AuthService.toDto(u); }
    @PostMapping("/forgot-password") public Map<String, String> forgot(@Valid @RequestBody ForgotRequest r) { return auth.forgotPassword(r.email()); }
    @PostMapping("/reset-password") public ResponseEntity<Map<String, String>> reset(@Valid @RequestBody ResetRequest r) {
        auth.resetPassword(r);
        return ResponseEntity.ok(Map.of("message", "Password updated"));
    }
}
