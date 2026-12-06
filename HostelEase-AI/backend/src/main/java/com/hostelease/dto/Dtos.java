package com.hostelease.dto;

import com.hostelease.enums.ComplaintStatus;
import com.hostelease.enums.Role;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    public record RegisterRequest(@NotBlank @Size(max = 120) String fullName,
                                  @NotBlank @Email @Size(max = 160) String email,
                                  @NotBlank @Size(min = 8, max = 72) String password,
                                  Long hostelId, @Size(max = 20) String roomNumber) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record ForgotRequest(@NotBlank @Email String email) {}
    public record ResetRequest(@NotBlank String token, @NotBlank @Size(min = 8, max = 72) String newPassword) {}
    public record UserDto(Long id, String fullName, String email, Role role, String roomNumber, boolean enabled) {}
    public record AuthResponse(String token, UserDto user) {}

    public record ComplaintRequest(@NotBlank @Size(max = 150) String title,
                                   @NotBlank @Size(min = 10, max = 2000) String description,
                                   @NotBlank String category, @NotBlank @Size(max = 100) String hostelBuilding,
                                   @NotBlank @Size(max = 20) String roomNumber,
                                   @NotBlank String priority, boolean anonymous) {}
    public record UpdateComplaintRequest(@NotBlank @Size(max = 150) String title,
                                         @NotBlank @Size(min = 10, max = 2000) String description) {}
    public record StatusRequest(@NotNull ComplaintStatus status, @Size(max = 500) String note,
                                @Size(max = 2000) String resolutionNotes) {}
    public record PriorityRequest(@NotBlank String priority) {}
    public record AssignRequest(Long wardenId) {}
    public record CommentRequest(@NotBlank @Size(max = 1000) String body) {}
    public record AnalyzeRequest(@NotBlank @Size(max = 3000) String text) {}
    public record RoleRequest(@NotNull Role role) {}
    public record EnabledRequest(boolean enabled) {}
    public record AnnouncementRequest(@NotBlank @Size(max = 150) String title, @NotBlank @Size(max = 2000) String body) {}
    public record HostelRequest(@NotBlank @Size(max = 100) String name, @Size(max = 255) String address) {}

    public record AnalysisDto(String sentimentLabel, int sentimentScore, String moodEmoji, String category,
                              String urgency, boolean hazardDetected, List<String> signals, String explanation,
                              String modelName, String modelVersion, String method, String language, String languageName,
                              LocalDateTime analyzedAt) {}

    public record ComplaintDto(Long id, String reference, String title, String description, String category,
                               String hostelBuilding, String roomNumber, String priority, ComplaintStatus status,
                               boolean anonymous, String studentName, String assignedTo, String resolutionNotes,
                               LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime resolvedAt,
                               AnalysisDto analysis) {}

    public record TimelineItem(String kind, String text, String actor, LocalDateTime at) {}
    public record NotificationDto(Long id, String message, Long complaintId, boolean read, LocalDateTime createdAt) {}
    public record AnnouncementDto(Long id, String title, String body, LocalDateTime createdAt) {}
    public record AuditDto(Long id, String actorEmail, String action, String details, LocalDateTime createdAt) {}
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}
