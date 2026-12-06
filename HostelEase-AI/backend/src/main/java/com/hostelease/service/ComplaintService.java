package com.hostelease.service;

import com.hostelease.audit.AuditService;
import com.hostelease.dto.Dtos.*;
import com.hostelease.entity.*;
import com.hostelease.enums.*;
import com.hostelease.exception.*;
import com.hostelease.nlp.NlpService;
import com.hostelease.repository.*;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;

@Service
public class ComplaintService {
    public static final List<String> CATEGORIES = List.of("Food and mess", "Water supply", "Electricity",
            "Wi-Fi and internet", "Room maintenance", "Cleanliness", "Washroom and sanitation", "Security", "Noise", "Other");
    public static final List<String> PRIORITIES = List.of("LOW", "MEDIUM", "HIGH", "CRITICAL");
    private static final SecureRandom RNG = new SecureRandom();

    private final ComplaintRepository complaints;
    private final CommentRepository comments;
    private final StatusHistoryRepository history;
    private final AnalysisRepository analyses;
    private final NotificationRepository notifications;
    private final UserRepository users;
    private final NlpService nlp;
    private final AuditService audit;

    public ComplaintService(ComplaintRepository complaints, CommentRepository comments, StatusHistoryRepository history,
                            AnalysisRepository analyses, NotificationRepository notifications, UserRepository users,
                            NlpService nlp, AuditService audit) {
        this.complaints = complaints; this.comments = comments; this.history = history; this.analyses = analyses;
        this.notifications = notifications; this.users = users; this.nlp = nlp; this.audit = audit;
    }

    // ---------- NLP ----------
    public AnalysisDto analyzeText(String text) {
        return toDto(nlp.analyze(text), null);
    }

    private static AnalysisDto toDto(NlpService.Analysis a, LocalDateTime at) {
        return new AnalysisDto(a.sentimentLabel(), a.sentimentScore(), a.moodEmoji(), a.category(), a.urgency(),
                a.hazardDetected(), a.signals(), a.explanation(), a.modelName(), a.modelVersion(), a.method(),
                a.language(), a.languageName(), at);
    }

    private static AnalysisDto toDto(SentimentAnalysis s) {
        List<String> sig = s.signals == null || s.signals.isBlank() ? List.of() : Arrays.asList(s.signals.split("\n"));
        return new AnalysisDto(s.sentimentLabel, s.sentimentScore, s.moodEmoji, s.predictedCategory, s.suggestedUrgency,
                s.hazardDetected, sig, s.explanation, s.modelName, s.modelVersion, "rule-based",
                s.language, NlpService.languageName(s.language), s.createdAt);
    }

    // ---------- helpers ----------
    private boolean isStaff(User u) { return u.role == Role.WARDEN || u.role == Role.ADMIN; }

    private Complaint load(Long id) {
        return complaints.findById(id).orElseThrow(() -> new NotFoundException("Complaint not found"));
    }

    /** Ownership/role check: students may only access their own complaints. */
    private Complaint loadAccessible(Long id, User viewer) {
        Complaint c = load(id);
        if (!isStaff(viewer) && !c.student.id.equals(viewer.id)) throw new AccessDeniedException("not owner");
        return c;
    }

    private String studentLabel(Complaint c, User viewer) {
        if (c.anonymous && viewer.role == Role.WARDEN) return "Anonymous student";
        if (c.anonymous && viewer.role == Role.STUDENT) return c.student.fullName + " (anonymous to staff)";
        return c.student.fullName;
    }

    private ComplaintDto dto(Complaint c, User viewer, boolean withAnalysis) {
        AnalysisDto a = null;
        if (withAnalysis) a = analyses.findFirstByComplaintOrderByIdDesc(c).map(ComplaintService::toDto).orElse(null);
        return new ComplaintDto(c.id, c.reference, c.title, c.description, c.category, c.hostelBuilding, c.roomNumber,
                c.priority, c.status, c.anonymous, studentLabel(c, viewer),
                c.assignedTo == null ? null : c.assignedTo.fullName, c.resolutionNotes,
                c.createdAt, c.updatedAt, c.resolvedAt, a);
    }

    private void notifyUser(User u, String msg, Long complaintId) {
        Notification n = new Notification();
        n.user = u; n.message = msg; n.complaintId = complaintId;
        notifications.save(n);
    }

    private void addHistory(Complaint c, ComplaintStatus from, ComplaintStatus to, User by, String note) {
        StatusHistory h = new StatusHistory();
        h.complaint = c; h.fromStatus = from; h.toStatus = to; h.changedBy = by; h.note = note;
        history.save(h);
    }

    private String newReference() {
        for (int i = 0; i < 10; i++) {
            String ref = "HE-" + Year.now().getValue() + "-" + String.format("%06d", RNG.nextInt(1_000_000));
            if (!complaints.existsByReference(ref)) return ref;
        }
        return "HE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // ---------- use cases ----------
    @Transactional
    public ComplaintDto create(User actor, ComplaintRequest r) {
        if (actor.role != Role.STUDENT) throw new AccessDeniedException("students only");
        if (!CATEGORIES.contains(r.category())) throw new BadRequestException("Unknown category");
        if (!PRIORITIES.contains(r.priority())) throw new BadRequestException("Unknown priority");
        User student = users.findById(actor.id).orElseThrow();
        NlpService.Analysis a = nlp.analyze(r.title() + ". " + r.description());

        Complaint c = new Complaint();
        c.reference = newReference();
        c.title = r.title().trim(); c.description = r.description().trim();
        c.category = r.category(); c.hostelBuilding = r.hostelBuilding().trim(); c.roomNumber = r.roomNumber().trim();
        // final priority = the higher of the student's choice and the rule-based hazard suggestion
        c.priority = PRIORITIES.get(Math.max(PRIORITIES.indexOf(r.priority()), PRIORITIES.indexOf(a.urgency())));
        c.status = ComplaintStatus.SUBMITTED;
        c.anonymous = r.anonymous();
        c.student = student;
        complaints.save(c);

        SentimentAnalysis s = new SentimentAnalysis();
        s.complaint = c; s.sentimentLabel = a.sentimentLabel(); s.sentimentScore = a.sentimentScore();
        s.moodEmoji = a.moodEmoji(); s.predictedCategory = a.category(); s.suggestedUrgency = a.urgency();
        s.hazardDetected = a.hazardDetected(); s.signals = String.join("\n", a.signals());
        s.explanation = a.explanation(); s.modelName = a.modelName(); s.modelVersion = a.modelVersion();
        s.language = a.language();
        analyses.save(s);

        addHistory(c, null, ComplaintStatus.SUBMITTED, student, "Complaint submitted");
        for (User w : users.findByRole(Role.WARDEN))
            notifyUser(w, "New " + c.priority + " complaint " + c.reference + ": " + c.title, c.id);
        audit.log(student.email, "COMPLAINT_CREATED", c.reference);
        return dto(c, student, true);
    }

    @Transactional(readOnly = true)
    public PageResponse<ComplaintDto> list(User viewer, String status, String category, String priority, String q,
                                           int page, int size) {
        ComplaintStatus st = status == null || status.isBlank() ? null : ComplaintStatus.valueOf(status);
        Long studentId = isStaff(viewer) ? null : viewer.id;
        Pageable p = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "id"));
        Page<Complaint> res = complaints.search(studentId, st, blank(category), blank(priority), blank(q), p);
        return new PageResponse<>(res.getContent().stream().map(c -> dto(c, viewer, true)).toList(),
                res.getNumber(), res.getSize(), res.getTotalElements(), res.getTotalPages());
    }

    private static String blank(String s) { return s == null || s.isBlank() ? null : s.trim(); }

    @Transactional(readOnly = true)
    public ComplaintDto get(Long id, User viewer) { return dto(loadAccessible(id, viewer), viewer, true); }

    @Transactional
    public ComplaintDto update(Long id, User viewer, UpdateComplaintRequest r) {
        Complaint c = loadAccessible(id, viewer);
        if (viewer.role != Role.STUDENT) throw new AccessDeniedException("owner only");
        if (c.status != ComplaintStatus.SUBMITTED) throw new BadRequestException("Only complaints that are still SUBMITTED can be edited");
        c.title = r.title().trim(); c.description = r.description().trim();
        audit.log(viewer.email, "COMPLAINT_EDITED", c.reference);
        return dto(complaints.save(c), viewer, true);
    }

    @Transactional
    public ComplaintDto changeStatus(Long id, User actor, StatusRequest r) {
        if (!isStaff(actor)) throw new AccessDeniedException("staff only");
        Complaint c = load(id);
        ComplaintStatus from = c.status, to = r.status();
        if (!from.canMoveTo(to)) throw new BadRequestException("Invalid status transition " + from + " -> " + to);
        if (to == ComplaintStatus.REJECTED && blank(r.note()) == null) throw new BadRequestException("A note is required when rejecting a complaint");
        if (to == ComplaintStatus.RESOLVED && blank(r.resolutionNotes()) == null) throw new BadRequestException("Resolution notes are required when resolving");
        User staff = users.findById(actor.id).orElseThrow();
        c.status = to;
        if (to == ComplaintStatus.RESOLVED) { c.resolvedAt = LocalDateTime.now(); c.resolutionNotes = r.resolutionNotes().trim(); }
        if (to == ComplaintStatus.ACKNOWLEDGED && c.assignedTo == null && staff.role == Role.WARDEN) c.assignedTo = staff;
        complaints.save(c);
        addHistory(c, from, to, staff, blank(r.note()));
        notifyUser(c.student, "Your complaint " + c.reference + " is now " + to, c.id);
        audit.log(staff.email, "STATUS_CHANGED", c.reference + " " + from + "->" + to);
        return dto(c, actor, true);
    }

    @Transactional
    public ComplaintDto overridePriority(Long id, User actor, String priority) {
        if (!isStaff(actor)) throw new AccessDeniedException("staff only");
        if (!PRIORITIES.contains(priority)) throw new BadRequestException("Unknown priority");
        Complaint c = load(id);
        String old = c.priority;
        c.priority = priority;
        complaints.save(c);
        audit.log(actor.email, "PRIORITY_OVERRIDDEN", c.reference + " " + old + "->" + priority);
        return dto(c, actor, true);
    }

    @Transactional
    public ComplaintDto assign(Long id, User actor, Long wardenId) {
        if (!isStaff(actor)) throw new AccessDeniedException("staff only");
        Complaint c = load(id);
        User w = users.findById(wardenId == null ? actor.id : wardenId).orElseThrow(() -> new NotFoundException("Warden not found"));
        if (w.role != Role.WARDEN) throw new BadRequestException("Assignee must be a warden");
        c.assignedTo = w;
        complaints.save(c);
        audit.log(actor.email, "COMPLAINT_ASSIGNED", c.reference + " -> " + w.email);
        return dto(c, actor, true);
    }

    @Transactional
    public ComplaintDto reopen(Long id, User actor) {
        Complaint c = loadAccessible(id, actor);
        if (actor.role != Role.STUDENT) throw new AccessDeniedException("owner only");
        if (!c.status.canMoveTo(ComplaintStatus.REOPENED)) throw new BadRequestException("Only RESOLVED or REJECTED complaints can be reopened");
        ComplaintStatus from = c.status;
        c.status = ComplaintStatus.REOPENED; c.resolvedAt = null;
        complaints.save(c);
        addHistory(c, from, ComplaintStatus.REOPENED, c.student, "Reopened by student");
        for (User w : users.findByRole(Role.WARDEN)) notifyUser(w, "Complaint " + c.reference + " was reopened", c.id);
        audit.log(actor.email, "COMPLAINT_REOPENED", c.reference);
        return dto(c, actor, true);
    }

    @Transactional
    public TimelineItem addComment(Long id, User actor, String body) {
        Complaint c = loadAccessible(id, actor);
        User author = users.findById(actor.id).orElseThrow();
        ComplaintComment cc = new ComplaintComment();
        cc.complaint = c; cc.author = author; cc.body = body.trim();
        comments.save(cc);
        if (isStaff(actor)) notifyUser(c.student, "New comment on " + c.reference, c.id);
        else if (c.assignedTo != null) notifyUser(c.assignedTo, "Student commented on " + c.reference, c.id);
        return new TimelineItem("COMMENT", cc.body, actorName(c, author, actor), cc.createdAt);
    }

    private String actorName(Complaint c, User who, User viewer) {
        if (c.anonymous && who.id.equals(c.student.id) && viewer.role == Role.WARDEN) return "Anonymous student";
        return who.fullName + " (" + who.role.name().toLowerCase() + ")";
    }

    @Transactional(readOnly = true)
    public List<TimelineItem> timeline(Long id, User viewer) {
        Complaint c = loadAccessible(id, viewer);
        List<TimelineItem> items = new ArrayList<>();
        for (StatusHistory h : history.findByComplaintOrderByCreatedAtAscIdAsc(c))
            items.add(new TimelineItem("STATUS",
                    (h.fromStatus == null ? "" : h.fromStatus + " \u2192 ") + h.toStatus + (h.note == null ? "" : " \u2014 " + h.note),
                    actorName(c, h.changedBy, viewer), h.createdAt));
        for (ComplaintComment cc : comments.findByComplaintOrderByCreatedAtAsc(c))
            items.add(new TimelineItem("COMMENT", cc.body, actorName(c, cc.author, viewer), cc.createdAt));
        items.sort(Comparator.comparing(TimelineItem::at, Comparator.nullsLast(Comparator.naturalOrder())));
        return items;
    }

    @Transactional(readOnly = true)
    public AnalysisDto analysis(Long id, User viewer) {
        Complaint c = loadAccessible(id, viewer);
        return analyses.findFirstByComplaintOrderByIdDesc(c).map(ComplaintService::toDto)
                .orElseThrow(() -> new NotFoundException("No analysis stored for this complaint"));
    }
}
