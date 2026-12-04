package com.qlktx.repository;

import com.qlktx.entity.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {
    long countByUsernameAndSucceededFalseAndAttemptedAtGreaterThanEqual(String username, LocalDateTime since);
}
