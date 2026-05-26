package com.homework.leave.controller;

import com.homework.leave.model.UserRole;
import com.homework.leave.service.AuthService;
import com.homework.leave.service.AuthSession;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String redirect,
            Model model) {
        model.addAttribute("role", resolveRole(role, redirect));
        model.addAttribute("redirect", redirect);
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String redirect,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Optional<AuthSession> user = authService.login(username, password);
        if (user.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "账号或密码不正确");
            redirectAttributes.addAttribute("role", resolveRole(role, redirect));
            if (StringUtils.hasText(redirect)) {
                redirectAttributes.addAttribute("redirect", redirect);
            }
            return "redirect:/login";
        }

        AuthSession authSession = user.get();
        authService.saveLogin(session, authSession);
        if (isAllowedRedirect(redirect, authSession.role())) {
            return "redirect:" + redirect;
        }
        return authSession.role() == UserRole.ADMIN ? "redirect:/admin/leaves" : "redirect:/student/leaves";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        authService.logout(session);
        return "redirect:/login";
    }

    private String resolveRole(String role, String redirect) {
        if (StringUtils.hasText(role)) {
            return role;
        }
        return StringUtils.hasText(redirect) && redirect.startsWith("/admin") ? "admin" : "student";
    }

    private boolean isAllowedRedirect(String redirect, UserRole role) {
        if (!StringUtils.hasText(redirect) || !redirect.startsWith("/")) {
            return false;
        }
        return role == UserRole.ADMIN ? redirect.startsWith("/admin") : redirect.startsWith("/student");
    }
}
