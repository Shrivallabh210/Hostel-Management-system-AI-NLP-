package com.hostelease.repository;
import com.hostelease.entity.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface AnalysisRepository extends JpaRepository<SentimentAnalysis, Long> {
    Optional<SentimentAnalysis> findFirstByComplaintOrderByIdDesc(Complaint c);
    List<SentimentAnalysis> findByComplaint(Complaint c);
}
