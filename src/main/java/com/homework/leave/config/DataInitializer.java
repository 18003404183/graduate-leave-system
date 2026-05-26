package com.homework.leave.config;

import com.homework.leave.dto.ContactForm;
import com.homework.leave.dto.LeaveRequestForm;
import com.homework.leave.dto.ReturnRequestForm;
import com.homework.leave.model.LeaveRequest;
import com.homework.leave.model.Student;
import com.homework.leave.model.UserAccount;
import com.homework.leave.model.UserRole;
import com.homework.leave.repository.StudentRepository;
import com.homework.leave.repository.UserAccountRepository;
import com.homework.leave.service.LeaveService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final UserAccountRepository userAccountRepository;
    private final LeaveService leaveService;

    public DataInitializer(
            StudentRepository studentRepository,
            UserAccountRepository userAccountRepository,
            LeaveService leaveService) {
        this.studentRepository = studentRepository;
        this.userAccountRepository = userAccountRepository;
        this.leaveService = leaveService;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0) {
            ensureDemoAccounts();
            return;
        }

        List<Student> students = List.of(
                student("2020090911004", "张小白", "电子信息工程学院", "电子信息工程专业", "2023", "202301班", "15300000000", true),
                student("2020090911005", "唐秀兰", "计算机学院", "软件工程专业", "2022", "202201班", "15300000001", true),
                student("2020090911006", "贺涛", "自动化学院", "控制工程专业", "2021", "202101班", "15300000002", true),
                student("2020090911007", "乔刚", "材料学院", "材料工程专业", "2023", "202302班", "15300000003", true),
                student("2020090911008", "江磊", "电子信息工程学院", "通信工程专业", "2022", "202202班", "15300000004", true));
        studentRepository.saveAll(students);
        userAccountRepository.save(user("admin", "admin123", "研究生院管理员", UserRole.ADMIN, null));
        for (Student student : students) {
            userAccountRepository.save(user(student.getStudentNo(), "123456", student.getName(), UserRole.STUDENT, student));
        }

        addContact(students.get(0).getId(), "张成", "父亲", "13800000000");
        addContact(students.get(0).getId(), "李敏", "母亲", "13900000000");

        LeaveRequest pending = leaveService.createLeave(students.get(0).getId(),
                leaveForm("探亲", "湖北省", "武汉市", "洪山区东湖新技术开发区珞喻路与民族大道交叉口",
                        LocalDateTime.now().plusDays(1).withHour(9).withMinute(0),
                        LocalDateTime.now().plusDays(3).withHour(18).withMinute(0),
                        "女朋友来武汉，请假出去陪几天", "张三", "13800000000"));
        leaveService.approveLeave(pending.getId());

        LeaveRequest approved = leaveService.createLeave(students.get(1).getId(),
                leaveForm("回家", "湖南省", "长沙市", "岳麓区麓山南路",
                        LocalDateTime.now().minusDays(5).withHour(9).withMinute(0),
                        LocalDateTime.now().plusDays(2).withHour(18).withMinute(0),
                        "家中有事，需要短期回家处理", "唐明", "13800000001"));
        leaveService.approveLeave(approved.getId());
        leaveService.approveLeave(approved.getId());

        LeaveRequest rejected = leaveService.createLeave(students.get(2).getId(),
                leaveForm("实习", "广东省", "深圳市", "南山区科技园",
                        LocalDateTime.now().minusDays(2).withHour(8).withMinute(30),
                        LocalDateTime.now().plusDays(16).withHour(18).withMinute(0),
                        "参加企业实习面试及现场交流", "贺青", "13800000002"));
        leaveService.rejectLeave(rejected.getId());

        LeaveRequest overdue = leaveService.createLeave(students.get(3).getId(),
                leaveForm("回家", "河南省", "郑州市", "金水区文化路",
                        LocalDateTime.now().minusDays(7).withHour(9).withMinute(0),
                        LocalDateTime.now().minusDays(1).withHour(18).withMinute(0),
                        "回家处理家庭事务", "乔文", "13800000003"));
        leaveService.approveLeave(overdue.getId());
        leaveService.approveLeave(overdue.getId());

        LeaveRequest returnLeave = leaveService.createLeave(students.get(4).getId(),
                leaveForm("就医", "湖北省", "武汉市", "同济医院",
                        LocalDateTime.now().minusDays(4).withHour(9).withMinute(0),
                        LocalDateTime.now().minusDays(1).withHour(18).withMinute(0),
                        "前往医院复查，需离校几日", "江海", "13800000004"));
        leaveService.approveLeave(returnLeave.getId());
        leaveService.approveLeave(returnLeave.getId());
        ReturnRequestForm returnForm = new ReturnRequestForm();
        returnForm.setDelayed(true);
        returnForm.setDelayedReturnDate(LocalDate.now().plusDays(2));
        returnForm.setReason("复查时间临时调整，申请延期返校。");
        leaveService.createReturnRequest(returnLeave.getId(), returnForm);
    }

    private void ensureDemoAccounts() {
        if (!userAccountRepository.existsByUsername("admin")) {
            userAccountRepository.save(user("admin", "admin123", "研究生院管理员", UserRole.ADMIN, null));
        }
        studentRepository.findAll().forEach(student -> {
            if (!userAccountRepository.existsByUsername(student.getStudentNo())) {
                userAccountRepository.save(user(student.getStudentNo(), "123456", student.getName(), UserRole.STUDENT, student));
            }
        });
    }

    private Student student(String studentNo, String name, String college, String major,
                            String grade, String className, String phone, boolean onCampus) {
        Student student = new Student();
        student.setStudentNo(studentNo);
        student.setName(name);
        student.setCollege(college);
        student.setMajor(major);
        student.setGrade(grade);
        student.setClassName(className);
        student.setPhone(phone);
        student.setOnCampus(onCampus);
        return student;
    }

    private UserAccount user(String username, String password, String displayName, UserRole role, Student student) {
        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setPassword(password);
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setStudent(student);
        return user;
    }

    private LeaveRequestForm leaveForm(String type, String province, String city, String address,
                                       LocalDateTime start, LocalDateTime end,
                                       String reason, String contactName, String contactPhone) {
        LeaveRequestForm form = new LeaveRequestForm();
        form.setLeavingWuhan(!"湖北省".equals(province) || !"武汉市".equals(city));
        form.setLeaveType(type);
        form.setDestinationProvince(province);
        form.setDestinationCity(city);
        form.setDestinationAddress(address);
        form.setStartTime(start);
        form.setEndTime(end);
        form.setReason(reason);
        form.setPhone("15300000000");
        form.setEmergencyContactName(contactName);
        form.setEmergencyContactPhone(contactPhone);
        form.setAttachmentNames("证明材料.jpg,行程截图.png");
        return form;
    }

    private void addContact(Long studentId, String name, String relationship, String phone) {
        ContactForm form = new ContactForm();
        form.setName(name);
        form.setRelationship(relationship);
        form.setPhone(phone);
        leaveService.addContact(studentId, form);
    }
}
