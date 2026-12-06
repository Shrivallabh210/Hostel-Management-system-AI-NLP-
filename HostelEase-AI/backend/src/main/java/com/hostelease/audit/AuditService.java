package com.hostelease.audit;

import com.hostelease.entity.AuditLog;
import com.hostelease.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

/** Writes audit entries. Never pass passwords or tokens as details. */
@Service
public class AuditService {
    private final AuditLogRepository repo;
    public AuditService(AuditLogRepository repo) { this.repo = repo; }
    public void log(String actorEmail, String action, String details) {
        AuditLog a = new AuditLog();
        a.actorEmail = actorEmail; a.action = action;
        a.details = details != null && details.length() > 500 ? details.substring(0, 500) : details;
        repo.save(a);
    }
}
