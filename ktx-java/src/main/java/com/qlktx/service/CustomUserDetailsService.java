package com.qlktx.service;

import com.qlktx.entity.User;
import com.qlktx.repository.LoginAttemptRepository;
import com.qlktx.repository.UserRepository;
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

    public CustomUserDetailsService(UserRepository userRepository, LoginAttemptRepository loginAttemptRepository) {
        this.userRepository = userRepository;
        this.loginAttemptRepository = loginAttemptRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String clean = username == null ? "" : username.trim();
        if (clean.length() > 100) clean = clean.substring(0, 100);

        long recentFailures = loginAttemptRepository.countByUsernameAndSucceededFalseAndAttemptedAtGreaterThanEqual(
                clean, LocalDateTime.now().minusMinutes(15));
        if (recentFailures >= 8) {
            throw new LockedException("Tài khoản tạm khóa đăng nhập do có nhiều lần thử sai. Hãy đợi 15 phút rồi thử lại.");
        }

        User user = userRepository.findByUsernameAndIsActiveTrue(clean)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + clean));

        List<SimpleGrantedAuthority> authorities = user.getUserRoles().stream()
                .map(ur -> new SimpleGrantedAuthority("ROLE_" + ur.getRole().getCode()))
                .toList();

        return new CustomUserPrincipal(user.getId(), user.getUsername(), user.getFullName(), user.getPasswordHash(), authorities);
    }
}
