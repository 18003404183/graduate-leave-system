package com.homework.leave.model;

public enum ReturnStatus {
    PENDING("审批中"),
    APPROVED("审批通过"),
    REJECTED("审批拒绝"),
    CONFIRMED("已返校");

    private final String label;

    ReturnStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
