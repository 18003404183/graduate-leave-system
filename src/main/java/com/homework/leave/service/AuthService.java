package com.homework.leave.service;

import com.homework.leave.model.UserAccount;
import com.homework.leave.repository.UserAccountRepository;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    public static final String SESSION_KEY = "LOGIN_USER";

    private final UserAccountRepository userAccountRepository;

    public AuthService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public Optional<AuthSession> login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            return Optional.empty();
        }
        return userAccountRepository.findByUsername(username.trim())
                .filter(account -> account.getPassword().equals(password))
                .map(this::toSession);
    }

    public AuthSession currentUser(HttpSession session) {
        Object user = session.getAttribute(SESSION_KEY);
        if (user instanceof AuthSession authSession) {
            return authSession;
        }
        throw new IllegalStateException("当前用户未登录");
    }

    public Long currentStudentId(HttpSession session) {
        AuthSession user = currentUser(session);
        if (!user.isStudent() || user.studentId() == null) {
            throw new IllegalStateException("当前账号不是学生账号");
        }
        return user.studentId();
    }

    public void saveLogin(HttpSession session, AuthSession authSession) {
        session.setAttribute(SESSION_KEY, authSession);
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }

    private AuthSession toSession(UserAccount account) {
        Long studentId = account.getStudent() == null ? null : account.getStudent().getId();
        return new AuthSession(
                account.getId(),
                account.getUsername(),
                account.getDisplayName(),
                account.getRole(),
                studentId);
    }
}
