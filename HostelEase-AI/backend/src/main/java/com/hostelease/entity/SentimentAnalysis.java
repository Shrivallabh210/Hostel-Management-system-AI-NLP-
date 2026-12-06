package com.hostelease.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name = "sentiment_analyses")
public class SentimentAnalysis {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "complaint_id") public Complaint complaint;
    @Column(name = "sentiment_label", nullable = false) public String sentimentLabel;
    @Column(name = "sentiment_score", nullable = false) public int sentimentScore;
    @Column(name = "mood_emoji", nullable = false) public String moodEmoji;
    @Column(name = "predicted_category", nullable = false) public String predictedCategory;
    @Column(name = "suggested_urgency", nullable = false) public String suggestedUrgency;
    @Column(name = "hazard_detected", nullable = false) public boolean hazardDetected;
    @Column(columnDefinition = "TEXT") public String signals;
    public String explanation;
    @Column(name = "model_name", nullable = false) public String modelName;
    @Column(name = "model_version", nullable = false) public String modelVersion;
    @Column(nullable = false) public String language = "en";
    @org.hibernate.annotations.CreationTimestamp @Column(name = "created_at", updatable = false) public LocalDateTime createdAt;
}
