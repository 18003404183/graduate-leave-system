package com.homework.leave.controller;

import com.homework.leave.dto.ContactForm;
import com.homework.leave.dto.LeaveRequestForm;
import com.homework.leave.dto.ReturnRequestForm;
import com.homework.leave.model.LeaveRequest;
import com.homework.leave.model.Student;
import com.homework.leave.service.AuthService;
import com.homework.leave.service.LeaveService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentController {

    private final LeaveService leaveService;
    private final AuthService authService;

    public StudentController(LeaveService leaveService, AuthService authService) {
        this.leaveService = leaveService;
        this.authService = authService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/student/leaves";
    }

    @GetMapping("/student/leaves")
    public String leaves(HttpSession session, Model model) {
        Student student = currentStudent(session);
        List<LeaveRequest> leaves = leaveService.listStudentLeaves(student.getId());
        model.addAttribute("student", student);
        model.addAttribute("leaves", leaves);
        model.addAttribute("active", "studentLeaves");
        return "student/leaves";
    }

    @GetMapping("/student/leaves/new")
    public String newLeave(HttpSession session, Model model) {
        Student student = currentStudent(session);
        LeaveRequestForm form = new LeaveRequestForm();
        form.setLeaveType("探亲");
        form.setDestinationProvince("湖北省");
        form.setDestinationCity("武汉市");
        form.setPhone(student.getPhone());
        leaveService.listContacts(student.getId()).stream().findFirst().ifPresent(contact -> {
            form.setEmergencyContactName(contact.getName());
            form.setEmergencyContactPhone(contact.getPhone());
        });
        form.setStartTime(LocalDateTime.now().plusDays(1).withMinute(0).withSecond(0).withNano(0));
        form.setEndTime(LocalDateTime.now().plusDays(3).withMinute(0).withSecond(0).withNano(0));
        model.addAttribute("form", form);
        model.addAttribute("student", student);
        model.addAttribute("active", "studentLeaves");
        return "student/leave-form";
    }

    @PostMapping("/student/leaves")
    public String createLeave(
            @Valid @ModelAttribute("form") LeaveRequestForm form,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        Student student = currentStudent(session);
        if (form.getStartTime() != null && form.getEndTime() != null && !form.getEndTime().isAfter(form.getStartTime())) {
            bindingResult.rejectValue("endTime", "time.invalid", "结束时间必须晚于开始时间");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("student", student);
            model.addAttribute("active", "studentLeaves");
            return "student/leave-form";
        }
        try {
            LeaveRequest request = leaveService.createLeave(student.getId(), form);
            redirectAttributes.addFlashAttribute("message", "请假申请已提交，等待审批。");
            return "redirect:/student/leaves/" + request.getId();
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("leave.invalid", exception.getMessage());
            model.addAttribute("student", student);
            model.addAttribute("active", "studentLeaves");
            return "student/leave-form";
        }
    }

    @GetMapping("/student/leaves/{id}")
    public String leaveDetail(@PathVariable Long id, HttpSession session, Model model) {
        model.addAttribute("leave", leaveService.getStudentLeave(id, authService.currentStudentId(session)));
        model.addAttribute("active", "studentLeaves");
        return "student/leave-detail";
    }

    @PostMapping("/student/leaves/{id}/cancel")
    public String cancelLeave(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        leaveService.cancelStudentLeave(id, authService.currentStudentId(session));
        redirectAttributes.addFlashAttribute("message", "请假申请已撤销。");
        return "redirect:/student/leaves/" + id;
    }

    @GetMapping("/student/leaves/{id}/return")
    public String returnForm(@PathVariable Long id, HttpSession session, Model model) {
        model.addAttribute("leave", leaveService.getStudentLeave(id, authService.currentStudentId(session)));
        model.addAttribute("form", new ReturnRequestForm());
        model.addAttribute("active", "studentLeaves");
        return "student/return-form";
    }

    @PostMapping("/student/leaves/{id}/return")
    public String createReturn(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") ReturnRequestForm form,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        Long studentId = authService.currentStudentId(session);
        LeaveRequest leave = leaveService.getStudentLeave(id, studentId);
        if (form.isDelayed() && form.getDelayedReturnDate() == null) {
            bindingResult.rejectValue("delayedReturnDate", "return.date.required", "请选择延期返校时间");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("leave", leave);
            model.addAttribute("active", "studentLeaves");
            return "student/return-form";
        }
        leaveService.createStudentReturnRequest(id, studentId, form);
        redirectAttributes.addFlashAttribute("message", "返校申请已提交。");
        return "redirect:/student/leaves/" + id;
    }

    @GetMapping("/student/records")
    public String records(HttpSession session, Model model) {
        Student student = currentStudent(session);
        model.addAttribute("student", student);
        model.addAttribute("leaves", leaveService.listStudentLeaves(student.getId()));
        model.addAttribute("active", "studentRecords");
        return "student/records";
    }

    @GetMapping("/student/more")
    public String more(HttpSession session, Model model) {
        Student student = currentStudent(session);
        model.addAttribute("student", student);
        model.addAttribute("contacts", leaveService.listContacts(student.getId()));
        model.addAttribute("active", "studentMore");
        return "student/more";
    }

    @GetMapping("/student/contacts/new")
    public String newContact(HttpSession session, Model model) {
        model.addAttribute("form", new ContactForm());
        model.addAttribute("contacts", leaveService.listContacts(authService.currentStudentId(session)));
        model.addAttribute("active", "contacts");
        return "student/contact-form";
    }

    @PostMapping("/student/contacts")
    public String addContact(
            @Valid @ModelAttribute("form") ContactForm form,
            BindingResult bindingResult,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        Student student = currentStudent(session);
        if (bindingResult.hasErrors()) {
            model.addAttribute("contacts", leaveService.listContacts(student.getId()));
            model.addAttribute("active", "contacts");
            return "student/contact-form";
        }
        leaveService.addContact(student.getId(), form);
        redirectAttributes.addFlashAttribute("message", "家庭联系人已添加。");
        return "redirect:/student/contacts/new";
    }

    private Student currentStudent(HttpSession session) {
        return leaveService.getStudent(authService.currentStudentId(session));
    }
}
