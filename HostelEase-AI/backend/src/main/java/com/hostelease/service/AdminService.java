package com.hostelease.service;

import com.hostelease.audit.AuditService;
import com.hostelease.dto.Dtos.*;
import com.hostelease.entity.*;
import com.hostelease.enums.Role;
import com.hostelease.exception.*;
import com.hostelease.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AdminService {
    private final UserRepository users;
    private final AuditLogRepository auditRepo;
    private final AnnouncementRepository announcements;
    private final HostelRepository hostels;
    private final NotificationRepository notifications;
    private final AuditService audit;

    public AdminService(UserRepository users, AuditLogRepository auditRepo, AnnouncementRepository announcements,
                        HostelRepository hostels, NotificationRepository notifications, AuditService audit) {
        this.users = users; this.auditRepo = auditRepo; this.announcements = announcements;
        this.hostels = hostels; this.notifications = notifications; this.audit = audit;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDto> users(int page, int size) {
        Page<User> p = users.findAll(PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by("id")));
        return new PageResponse<>(p.getContent().stream().map(AuthService::toDto).toList(), p.getNumber(), p.getSize(),
                p.getTotalElements(), p.getTotalPages());
    }

    @Transactional
    public UserDto setRole(Long id, Role role, User actor) {
        User u = users.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        if (u.id.equals(actor.id)) throw new BadRequestException("You cannot change your own role");
        Role old = u.role; u.role = role; users.save(u);
        audit.log(actor.email, "ROLE_CHANGED", u.email + " " + old + "->" + role);
        return AuthService.toDto(u);
    }

    @Transactional
    public UserDto setEnabled(Long id, boolean enabled, User actor) {
        User u = users.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        if (u.id.equals(actor.id)) throw new BadRequestException("You cannot disable your own account");
        u.enabled = enabled; users.save(u);
        audit.log(actor.email, enabled ? "USER_ENABLED" : "USER_DISABLED", u.email);
        return AuthService.toDto(u);
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditDto> auditLogs(int page, int size) {
        Page<AuditLog> p = auditRepo.findAll(PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "id")));
        return new PageResponse<>(p.getContent().stream().map(a -> new AuditDto(a.id, a.actorEmail, a.action, a.details, a.createdAt)).toList(),
                p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }

    public List<AnnouncementDto> announcements() {
        return announcements.findTop20ByOrderByIdDesc().stream()
                .map(a -> new AnnouncementDto(a.id, a.title, a.body, a.createdAt)).toList();
    }

    @Transactional
    public AnnouncementDto createAnnouncement(AnnouncementRequest r, User actor) {
        Announcement a = new Announcement();
        a.title = r.title().trim(); a.body = r.body().trim(); a.createdBy = actor.id;
        announcements.save(a);
        audit.log(actor.email, "ANNOUNCEMENT_CREATED", a.title);
        for (User s : users.findByRole(Role.STUDENT)) {
            Notification n = new Notification(); n.user = s; n.message = "Announcement: " + a.title; notifications.save(n);
        }
        return new AnnouncementDto(a.id, a.title, a.body, a.createdAt);
    }

    public List<Hostel> hostels() { return hostels.findAll(); }

    @Transactional
    public Hostel createHostel(HostelRequest r, User actor) {
        Hostel h = new Hostel(); h.name = r.name().trim(); h.address = r.address();
        hostels.save(h);
        audit.log(actor.email, "HOSTEL_CREATED", h.name);
        return h;
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> notifications(User u) {
        User ref = users.findById(u.id).orElseThrow();
        return notifications.findTop50ByUserOrderByIdDesc(ref).stream()
                .map(n -> new NotificationDto(n.id, n.message, n.complaintId, n.read, n.createdAt)).toList();
    }

    @Transactional
    public void markRead(Long id, User u) {
        Notification n = notifications.findById(id).orElseThrow(() -> new NotFoundException("Notification not found"));
        if (!n.user.id.equals(u.id)) throw new org.springframework.security.access.AccessDeniedException("not yours");
        n.read = true; notifications.save(n);
    }

    @Transactional
    public void markAllRead(User u) {
        User ref = users.findById(u.id).orElseThrow();
        notifications.findTop50ByUserOrderByIdDesc(ref).forEach(n -> { n.read = true; notifications.save(n); });
    }
}
