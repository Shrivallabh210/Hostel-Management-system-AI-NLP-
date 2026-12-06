package com.hostelease.entity;
import com.hostelease.enums.ComplaintStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "complaint_status_history")
public class StatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "complaint_id") public Complaint complaint;
    @Enumerated(EnumType.STRING) @Column(name = "from_status") public ComplaintStatus fromStatus;
    @Enumerated(EnumType.STRING) @Column(name = "to_status", nullable = false) public ComplaintStatus toStatus;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "changed_by") public User changedBy;
    public String note;
    @org.hibernate.annotations.CreationTimestamp @Column(name = "created_at", updatable = false) public LocalDateTime createdAt;
}
