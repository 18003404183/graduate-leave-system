package com.homework.leave.config;

import com.homework.leave.model.UserRole;
import com.homework.leave.service.AuthService;
import com.homework.leave.service.AuthSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false);
        AuthSession user = session == null ? null : (AuthSession) session.getAttribute(AuthService.SESSION_KEY);

        if (user == null) {
            response.sendRedirect("/login?redirect=" + URLEncoder.encode(fullPath(request), StandardCharsets.UTF_8));
            return false;
        }
        if (uri.startsWith("/student") && user.role() != UserRole.STUDENT) {
            response.sendRedirect("/login?role=student");
            return false;
        }
        if (uri.startsWith("/admin") && user.role() != UserRole.ADMIN) {
            response.sendRedirect("/login?role=admin");
            return false;
        }
        request.setAttribute("loginUser", user);
        return true;
    }

    private String fullPath(HttpServletRequest request) {
        String query = request.getQueryString();
        return query == null ? request.getRequestURI() : request.getRequestURI() + "?" + query;
    }
}
