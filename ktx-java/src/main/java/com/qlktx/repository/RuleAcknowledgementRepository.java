package com.qlktx.repository;

import com.qlktx.entity.RuleAcknowledgement;
import com.qlktx.entity.RuleAcknowledgementId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RuleAcknowledgementRepository extends JpaRepository<RuleAcknowledgement, RuleAcknowledgementId> {
    boolean existsByRuleIdAndStudentId(Long ruleId, Long studentId);
}
