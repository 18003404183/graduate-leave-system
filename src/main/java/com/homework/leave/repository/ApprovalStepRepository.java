package com.homework.leave.repository;

import com.homework.leave.model.ApprovalStep;
import com.homework.leave.model.ApprovalStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, Long> {

    Optional<ApprovalStep> findFirstByLeaveRequestIdAndStatusOrderByStepOrderAsc(
            Long leaveRequestId, ApprovalStatus status);

    Optional<ApprovalStep> findFirstByReturnRequestIdAndStatusOrderByStepOrderAsc(
            Long returnRequestId, ApprovalStatus status);
}
