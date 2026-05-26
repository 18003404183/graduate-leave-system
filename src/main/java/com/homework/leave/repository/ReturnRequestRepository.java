package com.homework.leave.repository;

import com.homework.leave.model.ReturnRequest;
import com.homework.leave.model.ReturnStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {

    @EntityGraph(attributePaths = {"leaveRequest", "leaveRequest.student", "approvalSteps"})
    List<ReturnRequest> findByStatusOrderByCreatedAtDesc(ReturnStatus status);

    @EntityGraph(attributePaths = {"leaveRequest", "leaveRequest.student", "approvalSteps"})
    List<ReturnRequest> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"leaveRequest", "leaveRequest.student", "approvalSteps"})
    Optional<ReturnRequest> findWithDetailsById(Long id);
}
