package com.qlktx.repository;

import com.qlktx.entity.DormitoryRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DormitoryRuleRepository extends JpaRepository<DormitoryRule, Long> {
    List<DormitoryRule> findAllByOrderByEffectiveFromDesc();
}
