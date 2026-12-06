package com.hostelease.entity;
import com.hostelease.enums.ComplaintStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "complaints")
public class Complaint {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false, unique = true) public String reference;
    @Column(nullable = false) public String title;
    @Column(nullable = false, columnDefinition = "TEXT") public String description;
    @Column(nullable = false) public String category;
    @Column(name = "hostel_building", nullable = false) public String hostelBuilding;
    @Column(name = "room_number", nullable = false) public String roomNumber;
    @Column(nullable = false) public String priority;
    @Enumerated(EnumType.STRING) @Column(nullable = false) public ComplaintStatus status;
    @Column(nullable = false) public boolean anonymous;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "student_id") public User student;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "assigned_to") public User assignedTo;
    @Column(name = "resolution_notes", columnDefinition = "TEXT") public String resolutionNotes;
    @org.hibernate.annotations.CreationTimestamp @Column(name = "created_at", updatable = false) public LocalDateTime createdAt;
    @org.hibernate.annotations.UpdateTimestamp @Column(name = "updated_at") public LocalDateTime updatedAt;
    @Column(name = "resolved_at") public LocalDateTime resolvedAt;
}
