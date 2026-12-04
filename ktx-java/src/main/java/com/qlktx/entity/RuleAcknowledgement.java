package com.qlktx.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "rule_acknowledgements")
@IdClass(RuleAcknowledgementId.class)
public class RuleAcknowledgement {
    @Id
    @Column(name = "rule_id")
    private Long ruleId;

    @Id
    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "acknowledged_at", nullable = false)
    private LocalDateTime acknowledgedAt = LocalDateTime.now();

    public Long getRuleId() { return ruleId; }
    public void setRuleId(Long ruleId) { this.ruleId = ruleId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public LocalDateTime getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
}
