package com.hostelease.service;

import com.hostelease.audit.AuditService;
import com.hostelease.dto.Dtos.StatusRequest;
import com.hostelease.entity.*;
import com.hostelease.enums.*;
import com.hostelease.exception.BadRequestException;
import com.hostelease.nlp.NlpService;
import com.hostelease.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.security.access.AccessDeniedException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComplaintServiceTest {
    ComplaintRepository complaints = mock(ComplaintRepository.class);
    UserRepository users = mock(UserRepository.class);
    ComplaintService svc;
    User owner, other, warden;
    Complaint complaint;

    static User user(long id, Role r) { User u = new User(); u.id = id; u.role = r; u.fullName = "U" + id; u.email = "u" + id + "@x.local"; return u; }

    @BeforeEach void setUp() {
        svc = new ComplaintService(complaints, mock(CommentRepository.class), mock(StatusHistoryRepository.class),
                mock(AnalysisRepository.class), mock(NotificationRepository.class), users, new NlpService(), mock(AuditService.class));
        owner = user(1, Role.STUDENT); other = user(2, Role.STUDENT); warden = user(3, Role.WARDEN);
        complaint = new Complaint(); complaint.id = 10L; complaint.student = owner; complaint.status = ComplaintStatus.SUBMITTED;
        when(complaints.findById(10L)).thenReturn(Optional.of(complaint));
    }

    @Test void studentCannotReadSomeoneElsesComplaint() {
        assertThrows(AccessDeniedException.class, () -> svc.get(10L, other));
    }
    @Test void studentCannotChangeStatus() {
        assertThrows(AccessDeniedException.class, () -> svc.changeStatus(10L, owner, new StatusRequest(ComplaintStatus.ACKNOWLEDGED, null, null)));
    }
    @Test void invalidTransitionRejected() {
        assertThrows(BadRequestException.class, () -> svc.changeStatus(10L, warden, new StatusRequest(ComplaintStatus.RESOLVED, null, "x")));
    }
    @Test void rejectionNeedsNote() {
        assertThrows(BadRequestException.class, () -> svc.changeStatus(10L, warden, new StatusRequest(ComplaintStatus.REJECTED, null, null)));
    }
}
