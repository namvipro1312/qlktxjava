package com.qlktx.entity;

import java.io.Serializable;
import java.util.Objects;

public class RuleAcknowledgementId implements Serializable {
    private Long ruleId;
    private Long studentId;

    public RuleAcknowledgementId() {}
    public RuleAcknowledgementId(Long ruleId, Long studentId) {
        this.ruleId = ruleId;
        this.studentId = studentId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RuleAcknowledgementId that)) return false;
        return Objects.equals(ruleId, that.ruleId) && Objects.equals(studentId, that.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ruleId, studentId);
    }
}
