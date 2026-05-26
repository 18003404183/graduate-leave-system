package com.homework.leave.model;

public enum LeaveStatus {
    PENDING("审批中"),
    APPROVED("已通过"),
    REJECTED("已拒绝"),
    CANCELLED("已撤销");

    private final String label;

    LeaveStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
