package com.qlktx.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

@Service
public class UserSessionService {
    public static final String SESSION_TOKEN_ATTRIBUTE = UserSessionService.class.getName() + ".token";

    private final JdbcTemplate jdbcTemplate;

    public UserSessionService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createSession(Authentication authentication, HttpServletRequest request) {
        if (!(authentication.getPrincipal() instanceof CustomUserPrincipal principal)) {
            throw new IllegalStateException("Không thể tạo phiên cho tài khoản chưa được xác thực.");
        }
        String token = SessionToken.create();
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        String agent = request.getHeader("User-Agent");
        jdbcTemplate.update("""
                INSERT INTO user_sessions (user_id, token_hash, created_at, expires_at, ip_address, user_agent)
                VALUES (?, ?, ?, ?, ?, ?)
                """, principal.getUserId(), SessionToken.hash(token), now, now.plusHours(10),
                request.getRemoteAddr(), agent == null ? null : agent.substring(0, Math.min(500, agent.length())));
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_TOKEN_ATTRIBUTE, token);
        session.setMaxInactiveInterval(10 * 60 * 60);
    }

    public Optional<CustomUserPrincipal> validate(Long userId, String token) {
        if (userId == null || token == null || token.isBlank()) return Optional.empty();
        String tokenHash = SessionToken.hash(token);
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        List<AccountSnapshot> accounts = jdbcTemplate.query("""
                SELECT u.username, u.full_name, u.password_hash
                FROM user_sessions s JOIN users u ON u.id=s.user_id
                WHERE s.user_id=? AND s.token_hash=? AND s.revoked_at IS NULL
                  AND s.expires_at>? AND u.is_active=1
                """, (rs, rowNum) -> new AccountSnapshot(rs.getString("username"),
                rs.getString("full_name"), rs.getString("password_hash")), userId, tokenHash, now);
        if (accounts.isEmpty()) return Optional.empty();

        AccountSnapshot account = accounts.getFirst();
        LinkedHashSet<String> roles = new LinkedHashSet<>();
        jdbcTemplate.query("""
                SELECT DISTINCT r.code
                FROM user_roles ur JOIN roles r ON r.id=ur.role_id
                WHERE ur.user_id=?
                """, (org.springframework.jdbc.core.RowCallbackHandler) rs -> roles.add(rs.getString(1)), userId);

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
        if (roles.contains("system_admin")) {
            jdbcTemplate.query("SELECT code FROM permissions",
                    (org.springframework.jdbc.core.RowCallbackHandler) rs -> authorities.add(
                            new SimpleGrantedAuthority("PERM_" + rs.getString(1))));
        } else {
            jdbcTemplate.query("""
                    SELECT DISTINCT p.code
                    FROM user_roles ur
                    JOIN role_permissions rp ON rp.role_id=ur.role_id
                    JOIN permissions p ON p.id=rp.permission_id
                    WHERE ur.user_id=?
                    """, (org.springframework.jdbc.core.RowCallbackHandler) rs -> authorities.add(
                    new SimpleGrantedAuthority("PERM_" + rs.getString(1))), userId);
        }
        return Optional.of(new CustomUserPrincipal(userId, account.username(), account.fullName(),
                account.passwordHash(), authorities));
    }

    public void revokeCurrentSession(HttpServletRequest request, Authentication authentication) {
        HttpSession session = request.getSession(false);
        if (session == null || !(authentication != null && authentication.getPrincipal() instanceof CustomUserPrincipal principal)) return;
        Object tokenValue = session.getAttribute(SESSION_TOKEN_ATTRIBUTE);
        if (tokenValue instanceof String token && !token.isBlank()) {
            jdbcTemplate.update("UPDATE user_sessions SET revoked_at=? WHERE user_id=? AND token_hash=? AND revoked_at IS NULL",
                    LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")), principal.getUserId(), SessionToken.hash(token));
        }
    }

    public void revokeAll(Long userId) {
        jdbcTemplate.update("UPDATE user_sessions SET revoked_at=? WHERE user_id=? AND revoked_at IS NULL",
                LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")), userId);
    }

    private record AccountSnapshot(String username, String fullName, String passwordHash) { }
}
