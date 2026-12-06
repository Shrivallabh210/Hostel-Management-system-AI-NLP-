package com.hostelease.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "audit_logs")
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(name = "actor_email", nullable = false) public String actorEmail;
    @Column(nullable = false) public String action;
    public String details;
    @org.hibernate.annotations.CreationTimestamp @Column(name = "created_at", updatable = false) public LocalDateTime createdAt;
}
