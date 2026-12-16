package com.qlktx.service;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

public class CustomUserPrincipal extends User {
    private final Long userId;
    private final String fullName;

    public CustomUserPrincipal(Long userId, String username, String fullName, String password,
                               Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.userId = userId;
        this.fullName = fullName;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean isStudent() {
        return getAuthorities().stream().anyMatch(a -> "ROLE_student".equals(a.getAuthority()));
    }

    public boolean hasPermission(String permission) {
        String authority = "PERM_" + permission;
        return getAuthorities().stream().anyMatch(a -> authority.equals(a.getAuthority()));
    }
}
