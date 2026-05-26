package com.homework.leave.service;

import com.homework.leave.model.ApprovalStep;
import com.homework.leave.model.LeaveRequest;
import com.homework.leave.model.ReturnRequest;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ApprovalFlowService {

    private static final int TWO_WEEKS_DAYS = 14;
    private static final int FOUR_WEEKS_DAYS = 28;
    private static final int EIGHT_WEEKS_DAYS = 56;

    public boolean exceedsSchoolLimit(LeaveRequest request) {
        return request.getDurationDays() > EIGHT_WEEKS_DAYS;
    }

    public List<ApprovalStep> buildLeaveSteps(LeaveRequest request) {
        long days = request.getDurationDays();
        List<Approver> approvers = new ArrayList<>();
        approvers.add(new Approver("审批人(导师)", "张三"));
        approvers.add(new Approver("审批人(辅导员)", "王贰"));

        if (days >= TWO_WEEKS_DAYS && days < FOUR_WEEKS_DAYS) {
            approvers.add(new Approver("审批人(学校党委副书记)", "贺磊"));
        } else if (days >= FOUR_WEEKS_DAYS && days <= EIGHT_WEEKS_DAYS) {
            approvers.add(new Approver("审批人(辅导员)", "沈秀兰"));
            approvers.add(new Approver("审批人(学校分管副院长)", "贺磊"));
            approvers.add(new Approver("审批人(学校党委书记)", "常明"));
        }

        List<ApprovalStep> steps = new ArrayList<>();
        for (int i = 0; i < approvers.size(); i++) {
            steps.add(toLeaveStep(approvers.get(i), i + 1, request));
        }
        return steps;
    }

    public List<ApprovalStep> buildReturnSteps(ReturnRequest request) {
        List<Approver> approvers = new ArrayList<>();
        approvers.add(new Approver("审批人(导师)", "张三"));
        approvers.add(new Approver("审批人(辅导员)", "王贰"));
        if (request.isDelayed()) {
            approvers.add(new Approver("审批人(学校党委副书记)", "贺磊"));
        }
        List<ApprovalStep> steps = new ArrayList<>();
        for (int i = 0; i < approvers.size(); i++) {
            steps.add(toReturnStep(approvers.get(i), i + 1, request));
        }
        return steps;
    }

    private ApprovalStep toLeaveStep(Approver approver, int order, LeaveRequest request) {
        ApprovalStep step = new ApprovalStep();
        step.setStepOrder(order);
        step.setApproverRole(approver.role());
        step.setApproverName(approver.name());
        step.setLeaveRequest(request);
        return step;
    }

    private ApprovalStep toReturnStep(Approver approver, int order, ReturnRequest request) {
        ApprovalStep step = new ApprovalStep();
        step.setStepOrder(order);
        step.setApproverRole(approver.role());
        step.setApproverName(approver.name());
        step.setReturnRequest(request);
        return step;
    }

    private record Approver(String role, String name) {
    }
}
