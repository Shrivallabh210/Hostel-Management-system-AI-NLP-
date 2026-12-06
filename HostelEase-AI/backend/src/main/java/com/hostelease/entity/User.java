package com.hostelease.entity;
import com.hostelease.enums.Role;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(name = "full_name", nullable = false) public String fullName;
    @Column(nullable = false, unique = true) public String email;
    @Column(name = "password_hash", nullable = false) public String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false) public Role role;
    @Column(name = "hostel_id") public Long hostelId;
    @Column(name = "room_number") public String roomNumber;
    @Column(nullable = false) public boolean enabled = true;
    @org.hibernate.annotations.CreationTimestamp @Column(name = "created_at", updatable = false) public LocalDateTime createdAt;
}
