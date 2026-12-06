package com.hostelease.repository;
import com.hostelease.entity.Hostel;
import org.springframework.data.jpa.repository.JpaRepository;
public interface HostelRepository extends JpaRepository<Hostel, Long> {}
