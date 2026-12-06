package com.hostelease.entity;
import jakarta.persistence.*;
@Entity @Table(name = "hostels")
public class Hostel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @Column(nullable = false, unique = true) public String name;
    public String address;
}
