package com.hostelease.service;

import com.hostelease.audit.AuditService;
import com.hostelease.dto.Dtos.*;
import com.hostelease.entity.User;
import com.hostelease.enums.Role;
import com.hostelease.exception.BadRequestException;
import com.hostelease.repository.UserRepository;
import com.hostelease.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {
    private record ResetToken(String email, Instant expires) {}
    private final Map<String, ResetToken> resetTokens = new ConcurrentHashMap<>();

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuditService audit;
    private final boolean demoMode;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt, AuditService audit,
                       @Value("${app.demo-mode:false}") boolean demoMode) {
        this.users = users; this.encoder = encoder; this.jwt = jwt; this.audit = audit; this.demoMode = demoMode;
    }

    public static UserDto toDto(User u) {
        return new UserDto(u.id, u.fullName, u.email, u.role, u.roomNumber, u.enabled);
    }

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        if (users.existsByEmailIgnoreCase(r.email())) throw new BadRequestException("Email is already registered");
        User u = new User();
        u.fullName = r.fullName().trim();
        u.email = r.email().trim().toLowerCase();
        u.passwordHash = encoder.encode(r.password());
        u.role = Role.STUDENT;                 // self-registration can only create students
        u.hostelId = r.hostelId();
        u.roomNumber = r.roomNumber();
        users.save(u);
        audit.log(u.email, "USER_REGISTERED", "role=STUDENT");
        return new AuthResponse(jwt.generate(u.email, u.role.name()), toDto(u));
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmailIgnoreCase(r.email()).orElseThrow(() -> new BadCredentialsException("bad"));
        if (!u.enabled || !encoder.matches(r.password(), u.passwordHash)) {
            audit.log(r.email(), "LOGIN_FAILED", null);
            throw new BadCredentialsException("bad");
        }
        audit.log(u.email, "LOGIN", null);
        return new AuthResponse(jwt.generate(u.email, u.role.name()), toDto(u));
    }

    /** Demo flow: a reset token is generated; in demo-mode it is returned in the response (no email server). */
    public Map<String, String> forgotPassword(String email) {
        var user = users.findByEmailIgnoreCase(email);
        String msg = "If the account exists, a reset token has been generated.";
        if (user.isPresent()) {
            String t = UUID.randomUUID().toString();
            resetTokens.put(t, new ResetToken(user.get().email, Instant.now().plusSeconds(900)));
            if (demoMode) return Map.of("message", msg, "demoResetToken", t);
        }
        return Map.of("message", msg);
    }

    @Transactional
    public void resetPassword(ResetRequest r) {
        ResetToken t = resetTokens.remove(r.token());
        if (t == null || t.expires().isBefore(Instant.now())) throw new BadRequestException("Invalid or expired reset token");
        User u = users.findByEmailIgnoreCase(t.email()).orElseThrow(() -> new BadRequestException("Invalid reset token"));
        u.passwordHash = encoder.encode(r.newPassword());
        users.save(u);
        audit.log(u.email, "PASSWORD_RESET", null);
    }
}
