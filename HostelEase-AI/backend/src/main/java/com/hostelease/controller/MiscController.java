package com.hostelease.controller;

import com.hostelease.dto.Dtos.*;
import com.hostelease.entity.*;
import com.hostelease.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class MiscController {
    private final AdminService svc;
    public MiscController(AdminService svc) { this.svc = svc; }

    @GetMapping("/api/notifications") public List<NotificationDto> notifications(@AuthenticationPrincipal User u) { return svc.notifications(u); }
    @PatchMapping("/api/notifications/{id}/read") public Map<String, String> read(@AuthenticationPrincipal User u, @PathVariable Long id) { svc.markRead(id, u); return Map.of("message", "ok"); }
    @PatchMapping("/api/notifications/read-all") public Map<String, String> readAll(@AuthenticationPrincipal User u) { svc.markAllRead(u); return Map.of("message", "ok"); }

    @GetMapping("/api/announcements") public List<AnnouncementDto> announcements() { return svc.announcements(); }
    @PostMapping("/api/admin/announcements") @ResponseStatus(HttpStatus.CREATED)
    public AnnouncementDto announce(@AuthenticationPrincipal User u, @Valid @RequestBody AnnouncementRequest r) { return svc.createAnnouncement(r, u); }

    @GetMapping("/api/admin/users") public PageResponse<UserDto> users(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) { return svc.users(page, size); }
    @PatchMapping("/api/admin/users/{id}/role") public UserDto role(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody RoleRequest r) { return svc.setRole(id, r.role(), u); }
    @PatchMapping("/api/admin/users/{id}/enabled") public UserDto enabled(@AuthenticationPrincipal User u, @PathVariable Long id, @RequestBody EnabledRequest r) { return svc.setEnabled(id, r.enabled(), u); }
    @GetMapping("/api/admin/audit-logs") public PageResponse<AuditDto> audit(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) { return svc.auditLogs(page, size); }

    @GetMapping("/api/hostels") public List<Hostel> hostels() { return svc.hostels(); }
    @PostMapping("/api/admin/hostels") @ResponseStatus(HttpStatus.CREATED)
    public Hostel hostel(@AuthenticationPrincipal User u, @Valid @RequestBody HostelRequest r) { return svc.createHostel(r, u); }
}
