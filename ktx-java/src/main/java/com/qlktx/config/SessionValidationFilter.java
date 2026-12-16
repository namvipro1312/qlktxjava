package com.qlktx.config;

import com.qlktx.service.CustomUserPrincipal;
import com.qlktx.service.UserSessionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class SessionValidationFilter extends OncePerRequestFilter {
    private final UserSessionService sessions;

    public SessionValidationFilter(UserSessionService sessions) {
        this.sessions = sessions;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current != null && current.isAuthenticated() && current.getPrincipal() instanceof CustomUserPrincipal principal) {
            HttpSession session = request.getSession(false);
            Object token = session == null ? null : session.getAttribute(UserSessionService.SESSION_TOKEN_ATTRIBUTE);
            var refreshed = sessions.validate(principal.getUserId(), token instanceof String value ? value : null);
            if (refreshed.isEmpty()) {
                SecurityContextHolder.clearContext();
                if (session != null) session.invalidate();
            } else {
                CustomUserPrincipal updated = refreshed.get();
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        updated, current.getCredentials(), updated.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        chain.doFilter(request, response);
    }
}
