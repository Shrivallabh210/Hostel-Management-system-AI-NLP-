package com.hostelease.controller;

import com.hostelease.dto.Dtos.*;
import com.hostelease.entity.User;
import com.hostelease.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class ComplaintController {
    private final ComplaintService svc;
    public ComplaintController(ComplaintService svc) { this.svc = svc; }

    @PostMapping("/api/complaints") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('STUDENT')")
    public ComplaintDto create(@AuthenticationPrincipal User u, @Valid @RequestBody ComplaintRequest r) { return svc.create(u, r); }

    @GetMapping("/api/complaints")
    public PageResponse<ComplaintDto> list(@AuthenticationPrincipal User u, @RequestParam(required = false) String status,
            @RequestParam(required = false) String category, @RequestParam(required = false) String priority,
            @RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return svc.list(u, status, category, priority, q, page, size);
    }

    @GetMapping("/api/complaints/{id}") public ComplaintDto get(@AuthenticationPrincipal User u, @PathVariable Long id) { return svc.get(id, u); }

    @PutMapping("/api/complaints/{id}") @PreAuthorize("hasRole('STUDENT')")
    public ComplaintDto update(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody UpdateComplaintRequest r) { return svc.update(id, u, r); }

    @PatchMapping("/api/complaints/{id}/status") @PreAuthorize("hasAnyRole('WARDEN','ADMIN')")
    public ComplaintDto status(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody StatusRequest r) { return svc.changeStatus(id, u, r); }

    @PatchMapping("/api/complaints/{id}/priority") @PreAuthorize("hasAnyRole('WARDEN','ADMIN')")
    public ComplaintDto priority(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody PriorityRequest r) { return svc.overridePriority(id, u, r.priority()); }

    @PatchMapping("/api/complaints/{id}/assign") @PreAuthorize("hasAnyRole('WARDEN','ADMIN')")
    public ComplaintDto assign(@AuthenticationPrincipal User u, @PathVariable Long id, @RequestBody(required = false) AssignRequest r) {
        return svc.assign(id, u, r == null ? null : r.wardenId());
    }

    @GetMapping("/api/complaints/{id}/timeline") public List<TimelineItem> timeline(@AuthenticationPrincipal User u, @PathVariable Long id) { return svc.timeline(id, u); }

    @PostMapping("/api/complaints/{id}/comments") @ResponseStatus(HttpStatus.CREATED)
    public TimelineItem comment(@AuthenticationPrincipal User u, @PathVariable Long id, @Valid @RequestBody CommentRequest r) { return svc.addComment(id, u, r.body()); }

    @PostMapping("/api/complaints/{id}/reopen") @PreAuthorize("hasRole('STUDENT')")
    public ComplaintDto reopen(@AuthenticationPrincipal User u, @PathVariable Long id) { return svc.reopen(id, u); }

    @GetMapping("/api/complaints/{id}/analysis") public AnalysisDto analysis(@AuthenticationPrincipal User u, @PathVariable Long id) { return svc.analysis(id, u); }

    @PostMapping("/api/ai/analyze") public AnalysisDto analyze(@Valid @RequestBody AnalyzeRequest r) { return svc.analyzeText(r.text()); }

    @GetMapping("/api/meta/options")
    public java.util.Map<String, Object> options() {
        return java.util.Map.of("categories", ComplaintService.CATEGORIES, "priorities", ComplaintService.PRIORITIES);
    }
}
