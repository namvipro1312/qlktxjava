package com.qlktx.config;

import com.qlktx.entity.LoginAttempt;
import com.qlktx.repository.LoginAttemptRepository;
import com.qlktx.repository.UserRepository;
import com.qlktx.service.UserSessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, UserSessionService sessions) throws Exception {
        var savedRequestHandler = new SavedRequestAwareAuthenticationSuccessHandler();
        savedRequestHandler.setDefaultTargetUrl("/Dormitory/Index");
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/favicon.ico", "/Account/Login", "/Account/Register", "/Account/Denied", "/Home/Error").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/Account/Login")
                .loginProcessingUrl("/Account/Login")
                // Keep the originally requested local page (ReturnUrl) after login.
                .successHandler((request, response, authentication) -> {
                    sessions.createSession(authentication, request);
                    savedRequestHandler.onAuthenticationSuccess(request, response, authentication);
                })
                .failureUrl("/Account/Login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/Account/Logout")
                .addLogoutHandler((request, response, authentication) -> sessions.revokeCurrentSession(request, authentication))
                .logoutSuccessUrl("/Account/Login?logout=true")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/Account/Denied")
            );
        http.addFilterBefore(new SessionValidationFilter(sessions), AuthorizationFilter.class);
        return http.build();
    }

    @Bean
    public ApplicationListener<AuthenticationSuccessEvent> loginSuccessListener(
            LoginAttemptRepository attemptRepo, UserRepository userRepo) {
        return event -> {
            String username = event.getAuthentication().getName();
            recordAttempt(attemptRepo, username, true);
            userRepo.findByUsername(username).ifPresent(u -> {
                u.setLastLoginAt(LocalDateTime.now());
                userRepo.save(u);
            });
        };
    }

    @Bean
    public ApplicationListener<AuthenticationFailureBadCredentialsEvent> loginFailureListener(
            LoginAttemptRepository attemptRepo) {
        return event -> recordAttempt(attemptRepo, String.valueOf(event.getAuthentication().getPrincipal()), false);
    }

    private void recordAttempt(LoginAttemptRepository repo, String username, boolean succeeded) {
        String ip = null;
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest req = attrs.getRequest();
            ip = req.getRemoteAddr();
        }
        LoginAttempt attempt = new LoginAttempt();
        attempt.setUsername(username != null && username.length() > 100 ? username.substring(0, 100) : String.valueOf(username));
        attempt.setIpAddress(ip);
        attempt.setSucceeded(succeeded);
        attempt.setAttemptedAt(LocalDateTime.now());
        repo.save(attempt);
    }
}
