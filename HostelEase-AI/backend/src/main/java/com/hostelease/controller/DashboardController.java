package com.hostelease.controller;

import com.hostelease.entity.User;
import com.hostelease.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService svc;
    public DashboardController(DashboardService svc) { this.svc = svc; }

    @GetMapping("/student") @PreAuthorize("hasRole('STUDENT')")
    public Map<String, Object> student(@AuthenticationPrincipal User u) { return svc.student(u); }
    @GetMapping("/warden") @PreAuthorize("hasAnyRole('WARDEN','ADMIN')")
    public Map<String, Object> warden(@AuthenticationPrincipal User u) { return svc.staff(u); }
    @GetMapping("/admin") @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> admin(@AuthenticationPrincipal User u) { return svc.staff(u); }
}
