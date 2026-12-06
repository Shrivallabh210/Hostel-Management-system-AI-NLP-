package com.hostelease.service;

import com.hostelease.entity.*;
import com.hostelease.enums.*;
import com.hostelease.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** All figures are computed from MySQL rows (aggregated in Java; fine for college-scale data). */
@Service
public class DashboardService {
    private final ComplaintRepository complaints;
    private final AnalysisRepository analyses;
    private final UserRepository users;
    private final AnnouncementRepository announcements;
    private final NotificationRepository notifications;

    public DashboardService(ComplaintRepository complaints, AnalysisRepository analyses, UserRepository users,
                            AnnouncementRepository announcements, NotificationRepository notifications) {
        this.complaints = complaints; this.analyses = analyses; this.users = users;
        this.announcements = announcements; this.notifications = notifications;
    }

    private static <T> Map<String, Long> countBy(Collection<T> items, Function<T, String> f) {
        return items.stream().collect(Collectors.groupingBy(f, TreeMap::new, Collectors.counting()));
    }

    private Map<String, Object> stats(List<Complaint> cs) {
        Map<String, Object> m = new LinkedHashMap<>();
        long total = cs.size();
        long resolved = cs.stream().filter(c -> c.status == ComplaintStatus.RESOLVED).count();
        long inProgress = cs.stream().filter(c -> c.status == ComplaintStatus.IN_PROGRESS).count();
        long pending = cs.stream().filter(c -> c.status == ComplaintStatus.SUBMITTED || c.status == ComplaintStatus.ACKNOWLEDGED
                || c.status == ComplaintStatus.REOPENED).count();
        m.put("total", total); m.put("pending", pending); m.put("inProgress", inProgress); m.put("resolved", resolved);
        m.put("resolutionRate", total == 0 ? 0.0 : Math.round(resolved * 1000.0 / total) / 10.0);
        m.put("byStatus", countBy(cs, c -> c.status.name()));
        m.put("byCategory", countBy(cs, c -> c.category));
        m.put("byPriority", countBy(cs, c -> c.priority));
        OptionalDouble avg = cs.stream().filter(c -> c.resolvedAt != null && c.createdAt != null)
                .mapToLong(c -> Duration.between(c.createdAt, c.resolvedAt).toMinutes()).average();
        m.put("avgResolutionHours", avg.isPresent() ? Math.round(avg.getAsDouble() / 6.0) / 10.0 : null);
        List<SentimentAnalysis> sa = cs.stream().map(c -> analyses.findFirstByComplaintOrderByIdDesc(c).orElse(null))
                .filter(Objects::nonNull).toList();
        m.put("sentimentDistribution", countBy(sa, s -> s.sentimentLabel));
        m.put("urgencyDistribution", countBy(sa, s -> s.suggestedUrgency));
        m.put("averageSentimentScore", sa.isEmpty() ? null : Math.round(sa.stream().mapToInt(s -> s.sentimentScore).average().orElse(0) * 10) / 10.0);
        m.put("monthlyTrend", cs.stream().filter(c -> c.createdAt != null)
                .collect(Collectors.groupingBy(c -> c.createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM")), TreeMap::new, Collectors.counting())));
        return m;
    }

    private List<Map<String, Object>> recent(List<Complaint> cs) {
        return cs.stream().sorted(Comparator.comparing((Complaint c) -> c.id).reversed()).limit(6)
                .map(c -> Map.<String, Object>of("id", c.id, "reference", c.reference, "title", c.title,
                        "status", c.status.name(), "priority", c.priority)).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> student(User viewer) {
        User u = users.findById(viewer.id).orElseThrow();
        List<Complaint> mine = complaints.findByStudent(u);
        Map<String, Object> m = stats(mine);
        m.put("recent", recent(mine));
        m.put("unreadNotifications", notifications.countByUserAndReadFalse(u));
        m.put("announcements", announcements.findTop20ByOrderByIdDesc().stream().limit(5)
                .map(a -> Map.of("id", a.id, "title", a.title, "body", a.body)).toList());
        return m;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> staff(User viewer) {
        List<Complaint> all = complaints.findAll();
        Map<String, Object> m = stats(all);
        m.put("recent", recent(all));
        m.put("highPriorityOpen", all.stream().filter(c -> (c.priority.equals("HIGH") || c.priority.equals("CRITICAL"))
                && c.status != ComplaintStatus.RESOLVED && c.status != ComplaintStatus.REJECTED).count());
        m.put("unassigned", all.stream().filter(c -> c.assignedTo == null && c.status != ComplaintStatus.RESOLVED).count());
        m.put("totalStudents", users.countByRole(Role.STUDENT));
        m.put("totalWardens", users.countByRole(Role.WARDEN));
        return m;
    }
}
