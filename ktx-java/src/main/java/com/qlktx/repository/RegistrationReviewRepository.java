package com.qlktx.repository;

import com.qlktx.entity.RegistrationReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegistrationReviewRepository extends JpaRepository<RegistrationReview, Long> {
    List<RegistrationReview> findByRegistrationIdOrderByReviewedAtDesc(Long registrationId);
}
