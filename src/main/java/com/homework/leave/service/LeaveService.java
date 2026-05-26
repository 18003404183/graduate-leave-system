package com.homework.leave.service;

import com.homework.leave.dto.ContactForm;
import com.homework.leave.dto.LeaveRequestForm;
import com.homework.leave.dto.ReturnRequestForm;
import com.homework.leave.model.ApprovalStatus;
import com.homework.leave.model.ApprovalStep;
import com.homework.leave.model.Contact;
import com.homework.leave.model.LeaveRequest;
import com.homework.leave.model.LeaveStatus;
import com.homework.leave.model.ReturnRequest;
import com.homework.leave.model.ReturnStatus;
import com.homework.leave.model.Student;
import com.homework.leave.repository.ApprovalStepRepository;
import com.homework.leave.repository.ContactRepository;
import com.homework.leave.repository.LeaveRequestRepository;
import com.homework.leave.repository.ReturnRequestRepository;
import com.homework.leave.repository.StudentRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class LeaveService {

    private static final String DEFAULT_COMMENT = "同意，注意安全并按时返校。";

    private final StudentRepository studentRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final ReturnRequestRepository returnRequestRepository;
    private final ApprovalStepRepository approvalStepRepository;
    private final ContactRepository contactRepository;
    private final ApprovalFlowService approvalFlowService;

    public LeaveService(
            StudentRepository studentRepository,
            LeaveRequestRepository leaveRequestRepository,
            ReturnRequestRepository returnRequestRepository,
            ApprovalStepRepository approvalStepRepository,
            ContactRepository contactRepository,
            ApprovalFlowService approvalFlowService) {
        this.studentRepository = studentRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.returnRequestRepository = returnRequestRepository;
        this.approvalStepRepository = approvalStepRepository;
        this.contactRepository = contactRepository;
        this.approvalFlowService = approvalFlowService;
    }

    public Student getDefaultStudent() {
        return studentRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("缺少演示学生数据"));
    }

    public Student getStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));
    }

    public List<LeaveRequest> listStudentLeaves(Long studentId) {
        return leaveRequestRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public LeaveRequest getLeave(Long leaveId) {
        LeaveRequest leave = leaveRequestRepository.findWithDetailsById(leaveId)
                .orElseThrow(() -> new IllegalArgumentException("请假申请不存在"));
        Hibernate.initialize(leave.getAttachmentNames());
        Hibernate.initialize(leave.getReturnRequests());
        return leave;
    }

    public LeaveRequest getStudentLeave(Long leaveId, Long studentId) {
        LeaveRequest leave = getLeave(leaveId);
        if (!leave.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("无权访问该请假申请");
        }
        return leave;
    }

    public ReturnRequest getReturn(Long returnId) {
        return returnRequestRepository.findWithDetailsById(returnId)
                .orElseThrow(() -> new IllegalArgumentException("返校申请不存在"));
    }

    public LeaveRequest createLeave(Long studentId, LeaveRequestForm form) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));
        LeaveRequest request = new LeaveRequest();
        request.setStudent(student);
        request.setLeavingWuhan(form.isLeavingWuhan());
        request.setLeaveType(form.getLeaveType());
        request.setDestinationProvince(form.getDestinationProvince());
        request.setDestinationCity(form.getDestinationCity());
        request.setDestinationAddress(form.getDestinationAddress());
        request.setStartTime(form.getStartTime());
        request.setEndTime(form.getEndTime());
        request.setReason(form.getReason());
        request.setPhone(form.getPhone());
        request.setEmergencyContactName(form.getEmergencyContactName());
        request.setEmergencyContactPhone(form.getEmergencyContactPhone());
        request.setCreatedAt(LocalDateTime.now());
        request.setAttachmentNames(parseAttachmentNames(form.getAttachmentNames()));
        if (approvalFlowService.exceedsSchoolLimit(request)) {
            throw new IllegalArgumentException("当前请假已经超过8周，按照学校规定不允许请假，请联系辅导员。");
        }
        approvalFlowService.buildLeaveSteps(request).forEach(request.getApprovalSteps()::add);
        return leaveRequestRepository.save(request);
    }

    public void cancelLeave(Long leaveId) {
        LeaveRequest request = getLeave(leaveId);
        if (request.getStatus() == LeaveStatus.PENDING) {
            request.setStatus(LeaveStatus.CANCELLED);
        }
    }

    public void cancelStudentLeave(Long leaveId, Long studentId) {
        LeaveRequest request = getStudentLeave(leaveId, studentId);
        if (request.getStatus() == LeaveStatus.PENDING) {
            request.setStatus(LeaveStatus.CANCELLED);
        }
    }

    public void approveLeave(Long leaveId) {
        LeaveRequest request = getLeave(leaveId);
        ApprovalStep step = approvalStepRepository
                .findFirstByLeaveRequestIdAndStatusOrderByStepOrderAsc(leaveId, ApprovalStatus.PENDING)
                .orElseThrow(() -> new IllegalStateException("没有待审批节点"));
        step.setStatus(ApprovalStatus.APPROVED);
        step.setComment(DEFAULT_COMMENT);
        step.setHandledAt(LocalDateTime.now());
        if (request.getApprovalSteps().stream().allMatch(ApprovalStep::isFinished)) {
            request.setStatus(LeaveStatus.APPROVED);
            request.getStudent().setOnCampus(false);
        }
    }

    public void rejectLeave(Long leaveId) {
        LeaveRequest request = getLeave(leaveId);
        ApprovalStep step = approvalStepRepository
                .findFirstByLeaveRequestIdAndStatusOrderByStepOrderAsc(leaveId, ApprovalStatus.PENDING)
                .orElseThrow(() -> new IllegalStateException("没有待审批节点"));
        step.setStatus(ApprovalStatus.REJECTED);
        step.setComment("请假材料或时间安排不符合要求，请修改后重新提交。");
        step.setHandledAt(LocalDateTime.now());
        request.setStatus(LeaveStatus.REJECTED);
    }

    public ReturnRequest createReturnRequest(Long leaveId, ReturnRequestForm form) {
        LeaveRequest leave = getLeave(leaveId);
        if (leave.getStatus() != LeaveStatus.APPROVED) {
            throw new IllegalArgumentException("只有审批通过的请假才能申请返校。");
        }
        ReturnRequest request = new ReturnRequest();
        request.setLeaveRequest(leave);
        request.setDelayed(form.isDelayed());
        request.setDelayedReturnDate(form.getDelayedReturnDate());
        request.setReason(form.getReason());
        request.setCreatedAt(LocalDateTime.now());
        approvalFlowService.buildReturnSteps(request).forEach(request.getApprovalSteps()::add);
        leave.getReturnRequests().add(request);
        return returnRequestRepository.save(request);
    }

    public ReturnRequest createStudentReturnRequest(Long leaveId, Long studentId, ReturnRequestForm form) {
        getStudentLeave(leaveId, studentId);
        return createReturnRequest(leaveId, form);
    }

    public void approveReturn(Long returnId) {
        ReturnRequest request = getReturn(returnId);
        ApprovalStep step = approvalStepRepository
                .findFirstByReturnRequestIdAndStatusOrderByStepOrderAsc(returnId, ApprovalStatus.PENDING)
                .orElseThrow(() -> new IllegalStateException("没有待审批节点"));
        step.setStatus(ApprovalStatus.APPROVED);
        step.setComment("同意返校，返校后请及时完成销假。");
        step.setHandledAt(LocalDateTime.now());
        if (request.getApprovalSteps().stream().allMatch(ApprovalStep::isFinished)) {
            request.setStatus(ReturnStatus.APPROVED);
            request.getLeaveRequest().getStudent().setOnCampus(true);
        }
    }

    public void rejectReturn(Long returnId) {
        ReturnRequest request = getReturn(returnId);
        ApprovalStep step = approvalStepRepository
                .findFirstByReturnRequestIdAndStatusOrderByStepOrderAsc(returnId, ApprovalStatus.PENDING)
                .orElseThrow(() -> new IllegalStateException("没有待审批节点"));
        step.setStatus(ApprovalStatus.REJECTED);
        step.setComment("返校条件暂不满足，请补充材料后重新提交。");
        step.setHandledAt(LocalDateTime.now());
        request.setStatus(ReturnStatus.REJECTED);
    }

    public List<LeaveRequest> listAllLeaves() {
        return leaveRequestRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<LeaveRequest> listPendingLeaves() {
        return leaveRequestRepository.findByStatusOrderByCreatedAtDesc(LeaveStatus.PENDING);
    }

    public List<ReturnRequest> listAllReturns() {
        return returnRequestRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<ReturnRequest> listPendingReturns() {
        return returnRequestRepository.findByStatusOrderByCreatedAtDesc(ReturnStatus.PENDING);
    }

    public List<LeaveRequest> listOverdueLeaves() {
        LocalDateTime now = LocalDateTime.now();
        return listAllLeaves().stream()
                .filter(request -> request.isOverdue(now))
                .toList();
    }

    public List<Contact> listContacts(Long studentId) {
        return contactRepository.findByStudentIdOrderByIdDesc(studentId);
    }

    public Contact addContact(Long studentId, ContactForm form) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));
        Contact contact = new Contact();
        contact.setStudent(student);
        contact.setName(form.getName());
        contact.setRelationship(form.getRelationship());
        contact.setPhone(form.getPhone());
        return contactRepository.save(contact);
    }

    public Map<String, Long> countByLeaveType() {
        return listAllLeaves().stream()
                .collect(Collectors.groupingBy(LeaveRequest::getLeaveType, Collectors.counting()));
    }

    public Map<String, Long> countByProvince() {
        return listAllLeaves().stream()
                .filter(LeaveRequest::isLeavingWuhan)
                .collect(Collectors.groupingBy(LeaveRequest::getDestinationProvince, Collectors.counting()));
    }

    public Map<String, Long> countByCollege() {
        return listAllLeaves().stream()
                .collect(Collectors.groupingBy(request -> request.getStudent().getCollege(), Collectors.counting()));
    }

    public Map<Student, Long> leaveRank() {
        return listAllLeaves().stream()
                .collect(Collectors.groupingBy(LeaveRequest::getStudent, Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<Student, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        java.util.LinkedHashMap::new));
    }

    public long countStudents() {
        return studentRepository.count();
    }

    public long countStudentsOnCampus() {
        return studentRepository.findAll().stream().filter(Student::isOnCampus).count();
    }

    public List<Student> searchStudents(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return studentRepository.findAll();
        }
        return studentRepository.findByNameContainingOrStudentNoContaining(keyword, keyword);
    }

    private List<String> parseAttachmentNames(String attachmentNames) {
        if (!StringUtils.hasText(attachmentNames)) {
            return List.of();
        }
        return Arrays.stream(attachmentNames.split("[,，\\n]"))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toList();
    }

    public Map<Long, ApprovalStep> nextLeaveSteps(List<LeaveRequest> requests) {
        return requests.stream()
                .filter(request -> request.getApprovalSteps().stream()
                        .anyMatch(step -> step.getStatus() == ApprovalStatus.PENDING))
                .collect(Collectors.toMap(
                        LeaveRequest::getId,
                        request -> request.getApprovalSteps().stream()
                                .filter(step -> step.getStatus() == ApprovalStatus.PENDING)
                                .findFirst()
                                .orElse(null)));
    }

    public Map<Long, ApprovalStep> nextReturnSteps(List<ReturnRequest> requests) {
        return requests.stream()
                .filter(request -> request.getApprovalSteps().stream()
                        .anyMatch(step -> step.getStatus() == ApprovalStatus.PENDING))
                .collect(Collectors.toMap(
                        ReturnRequest::getId,
                        request -> request.getApprovalSteps().stream()
                                .filter(step -> step.getStatus() == ApprovalStatus.PENDING)
                                .findFirst()
                                .orElse(null)));
    }
}
