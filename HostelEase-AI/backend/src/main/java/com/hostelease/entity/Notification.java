package com.hostelease.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "user_id") public User user;
    @Column(nullable = false) public String message;
    @Column(name = "complaint_id") public Long complaintId;
    @Column(name = "is_read", nullable = false) public boolean read;
    @org.hibernate.annotations.CreationTimestamp @Column(name = "created_at", updatable = false) public LocalDateTime createdAt;
}
