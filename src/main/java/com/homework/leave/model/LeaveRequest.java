package com.homework.leave.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class LeaveRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    private boolean leavingWuhan;

    private String leaveType;

    private String destinationProvince;

    private String destinationCity;

    private String destinationAddress;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String reason;

    private String phone;

    private String emergencyContactName;

    private String emergencyContactPhone;

    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    private LeaveStatus status = LeaveStatus.PENDING;

    @ElementCollection
    private List<String> attachmentNames = new ArrayList<>();

    @OneToMany(mappedBy = "leaveRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stepOrder ASC")
    private List<ApprovalStep> approvalSteps = new ArrayList<>();

    @OneToMany(mappedBy = "leaveRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private List<ReturnRequest> returnRequests = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public boolean isLeavingWuhan() {
        return leavingWuhan;
    }

    public void setLeavingWuhan(boolean leavingWuhan) {
        this.leavingWuhan = leavingWuhan;
    }

    public String getLeaveType() {
        return leaveType;
    }

    public void setLeaveType(String leaveType) {
        this.leaveType = leaveType;
    }

    public String getDestinationProvince() {
        return destinationProvince;
    }

    public void setDestinationProvince(String destinationProvince) {
        this.destinationProvince = destinationProvince;
    }

    public String getDestinationCity() {
        return destinationCity;
    }

    public void setDestinationCity(String destinationCity) {
        this.destinationCity = destinationCity;
    }

    public String getDestinationAddress() {
        return destinationAddress;
    }

    public void setDestinationAddress(String destinationAddress) {
        this.destinationAddress = destinationAddress;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }

    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LeaveStatus getStatus() {
        return status;
    }

    public void setStatus(LeaveStatus status) {
        this.status = status;
    }

    public List<String> getAttachmentNames() {
        return attachmentNames;
    }

    public void setAttachmentNames(List<String> attachmentNames) {
        this.attachmentNames = attachmentNames;
    }

    public List<ApprovalStep> getApprovalSteps() {
        return approvalSteps;
    }

    public List<ReturnRequest> getReturnRequests() {
        return returnRequests;
    }

    public long getDurationHours() {
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            return 0;
        }
        return Duration.between(startTime, endTime).toHours();
    }

    public long getDurationDays() {
        long hours = getDurationHours();
        return Math.max(1, (long) Math.ceil(hours / 24.0));
    }

    public String getDurationLabel() {
        long hours = getDurationHours();
        long days = hours / 24;
        long leftHours = hours % 24;
        if (leftHours == 0) {
            return days + "天";
        }
        return days + "天" + leftHours + "小时";
    }

    public String getDestinationSummary() {
        return String.join(" ",
                nullToBlank(destinationProvince),
                nullToBlank(destinationCity),
                nullToBlank(destinationAddress)).trim();
    }

    public boolean isOverdue(LocalDateTime now) {
        return status == LeaveStatus.APPROVED
                && endTime != null
                && endTime.isBefore(now)
                && returnRequests.stream().noneMatch(ReturnRequest::isCompleted);
    }

    public boolean hasActiveReturnRequest() {
        return returnRequests.stream().anyMatch(request -> request.getStatus() == ReturnStatus.PENDING);
    }

    private String nullToBlank(String value) {
        return value == null ? "" : value;
    }
}
