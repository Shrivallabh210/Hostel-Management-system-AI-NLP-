package com.hostelease.repository;
import com.hostelease.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByComplaintOrderByCreatedAtAscIdAsc(Complaint c);
}
