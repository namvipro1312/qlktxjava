package com.qlktx.service;

import com.qlktx.entity.User;
import com.qlktx.repository.LoginAttemptRepository;
import com.qlktx.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final JdbcTemplate jdbcTemplate;

    public CustomUserDetailsService(UserRepository userRepository, LoginAttemptRepository loginAttemptRepository,
                                    JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.loginAttemptRepository = loginAttemptRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        final String clean = (username == null ? "" : username.trim());
        final String bounded = clean.length() > 100 ? clean.substring(0, 100) : clean;

        long recentFailures = loginAttemptRepository.countByUsernameAndSucceededFalseAndAttemptedAtGreaterThanEqual(
                bounded, LocalDateTime.now().minusMinutes(15));
        if (recentFailures >= 8) {
            throw new LockedException("Tài khoản tạm khóa đăng nhập do có nhiều lần thử sai. Hãy đợi 15 phút rồi thử lại.");
        }

        User user = userRepository.findByUsernameAndIsActiveTrue(bounded)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + bounded));

        List<SimpleGrantedAuthority> authorities = user.getUserRoles().stream()
                .map(ur -> new SimpleGrantedAuthority("ROLE_" + ur.getRole().getCode()))
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
        jdbcTemplate.query("""
                SELECT DISTINCT p.code
                FROM user_roles ur
                JOIN role_permissions rp ON rp.role_id = ur.role_id
                JOIN permissions p ON p.id = rp.permission_id
                WHERE ur.user_id = ?
                """, (org.springframework.jdbc.core.RowCallbackHandler) rs ->
                authorities.add(new SimpleGrantedAuthority("PERM_" + rs.getString(1))), user.getId());

        return new CustomUserPrincipal(user.getId(), user.getUsername(), user.getFullName(), user.getPasswordHash(), authorities);
    }
}
