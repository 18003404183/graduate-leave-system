package com.homework.leave.model;

public enum ApprovalStatus {
    PENDING("待审批"),
    APPROVED("已同意"),
    REJECTED("已拒绝"),
    AUTO_APPROVED("自动同意");

    private final String label;

    ApprovalStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
