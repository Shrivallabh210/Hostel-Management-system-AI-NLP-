package com.hostelease.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "complaint_comments")
public class ComplaintComment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "complaint_id") public Complaint complaint;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "author_id") public User author;
    @Column(nullable = false, columnDefinition = "TEXT") public String body;
    @org.hibernate.annotations.CreationTimestamp @Column(name = "created_at", updatable = false) public LocalDateTime createdAt;
}
