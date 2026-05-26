package com.homework.leave.controller;

import com.homework.leave.model.LeaveRequest;
import com.homework.leave.model.ReturnRequest;
import com.homework.leave.service.LeaveService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final LeaveService leaveService;

    public AdminController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @GetMapping
    public String redirectToLeaves() {
        return "redirect:/admin/leaves";
    }

    @GetMapping("/leaves")
    public String leaveApprovals(Model model) {
        List<LeaveRequest> leaves = leaveService.listPendingLeaves();
        model.addAttribute("active", "leaves");
        model.addAttribute("leaves", leaves);
        model.addAttribute("nextSteps", leaveService.nextLeaveSteps(leaves));
        return "admin/leaves";
    }

    @GetMapping("/leaves/{id}")
    public String leaveDetail(@PathVariable Long id, Model model) {
        model.addAttribute("leave", leaveService.getLeave(id));
        model.addAttribute("active", "leaves");
        return "admin/leave-detail";
    }

    @PostMapping("/leaves/{id}/approve")
    public String approveLeave(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        leaveService.approveLeave(id);
        redirectAttributes.addFlashAttribute("message", "已同意当前请假审批节点。");
        return "redirect:/admin/leaves/" + id;
    }

    @PostMapping("/leaves/{id}/reject")
    public String rejectLeave(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        leaveService.rejectLeave(id);
        redirectAttributes.addFlashAttribute("message", "已拒绝该请假申请。");
        return "redirect:/admin/leaves/" + id;
    }

    @GetMapping("/returns")
    public String returnApprovals(Model model) {
        List<ReturnRequest> returns = leaveService.listPendingReturns();
        model.addAttribute("active", "returns");
        model.addAttribute("returns", returns);
        model.addAttribute("nextSteps", leaveService.nextReturnSteps(returns));
        return "admin/returns";
    }

    @GetMapping("/returns/{id}")
    public String returnDetail(@PathVariable Long id, Model model) {
        model.addAttribute("returnRequest", leaveService.getReturn(id));
        model.addAttribute("active", "returns");
        return "admin/return-detail";
    }

    @PostMapping("/returns/{id}/approve")
    public String approveReturn(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        leaveService.approveReturn(id);
        redirectAttributes.addFlashAttribute("message", "已同意当前返校审批节点。");
        return "redirect:/admin/returns/" + id;
    }

    @PostMapping("/returns/{id}/reject")
    public String rejectReturn(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        leaveService.rejectReturn(id);
        redirectAttributes.addFlashAttribute("message", "已拒绝该返校申请。");
        return "redirect:/admin/returns/" + id;
    }

    @GetMapping("/overdue")
    public String overdue(Model model) {
        List<LeaveRequest> leaves = leaveService.listOverdueLeaves();
        model.addAttribute("active", "overdue");
        model.addAttribute("leaves", leaves);
        return "admin/overdue";
    }

    @GetMapping("/rank")
    public String rank(Model model) {
        model.addAttribute("active", "rank");
        model.addAttribute("rank", leaveService.leaveRank());
        return "admin/rank";
    }

    @GetMapping("/records")
    public String records(@RequestParam(required = false) String keyword, Model model) {
        List<LeaveRequest> leaves = leaveService.listAllLeaves().stream()
                .filter(leave -> keyword == null
                        || keyword.isBlank()
                        || leave.getStudent().getName().contains(keyword)
                        || leave.getStudent().getStudentNo().contains(keyword))
                .toList();
        model.addAttribute("active", "records");
        model.addAttribute("keyword", keyword);
        model.addAttribute("leaves", leaves);
        return "admin/records";
    }

    @GetMapping("/status")
    public String liveStatus(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("active", "status");
        model.addAttribute("keyword", keyword);
        model.addAttribute("students", leaveService.searchStudents(keyword));
        model.addAttribute("leaves", leaveService.listAllLeaves());
        return "admin/status";
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        long total = leaveService.countStudents();
        long onCampus = leaveService.countStudentsOnCampus();
        model.addAttribute("active", "statistics");
        model.addAttribute("total", total);
        model.addAttribute("onCampus", onCampus);
        model.addAttribute("offCampus", total - onCampus);
        model.addAttribute("typeStats", leaveService.countByLeaveType());
        model.addAttribute("provinceStats", leaveService.countByProvince());
        model.addAttribute("collegeStats", leaveService.countByCollege());
        return "admin/statistics";
    }

    @GetMapping("/more")
    public String more(Model model) {
        model.addAttribute("active", "more");
        return "admin/more";
    }
}
