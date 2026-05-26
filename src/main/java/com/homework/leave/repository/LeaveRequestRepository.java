package com.homework.leave.repository;

import com.homework.leave.model.LeaveRequest;
import com.homework.leave.model.LeaveStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    @EntityGraph(attributePaths = {"student", "approvalSteps"})
    List<LeaveRequest> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "approvalSteps"})
    Optional<LeaveRequest> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"student", "approvalSteps"})
    List<LeaveRequest> findByStatusOrderByCreatedAtDesc(LeaveStatus status);

    @EntityGraph(attributePaths = {"student", "approvalSteps"})
    List<LeaveRequest> findAllByOrderByCreatedAtDesc();
}
