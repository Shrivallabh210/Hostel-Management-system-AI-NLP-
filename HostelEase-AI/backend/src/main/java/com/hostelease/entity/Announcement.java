package com.hostelease.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "announcements")
public class Announcement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false) public String title;
    @Column(nullable = false, columnDefinition = "TEXT") public String body;
    @Column(name = "created_by") public Long createdBy;
    @org.hibernate.annotations.CreationTimestamp @Column(name = "created_at", updatable = false) public LocalDateTime createdAt;
}
