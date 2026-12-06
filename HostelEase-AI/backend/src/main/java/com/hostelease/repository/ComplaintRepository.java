package com.hostelease.repository;
import com.hostelease.entity.*;
import com.hostelease.enums.ComplaintStatus;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    @Query("""
        select c from Complaint c
        where (:studentId is null or c.student.id = :studentId)
          and (:status is null or c.status = :status)
          and (:category is null or c.category = :category)
          and (:priority is null or c.priority = :priority)
          and (:q is null or lower(c.title) like lower(concat('%', :q, '%'))
               or lower(c.reference) like lower(concat('%', :q, '%')))
        """)
    Page<Complaint> search(@Param("studentId") Long studentId, @Param("status") ComplaintStatus status,
                           @Param("category") String category, @Param("priority") String priority,
                           @Param("q") String q, Pageable pageable);
    List<Complaint> findByStudent(User student);
    long countByStatus(ComplaintStatus s);
    long countByStudentAndStatus(User student, ComplaintStatus s);
    long countByStudent(User student);
    boolean existsByReference(String reference);
}
