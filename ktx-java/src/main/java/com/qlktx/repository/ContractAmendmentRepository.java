package com.qlktx.repository;

import com.qlktx.entity.ContractAmendment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContractAmendmentRepository extends JpaRepository<ContractAmendment, Long> {
    List<ContractAmendment> findByContractIdOrderByEffectiveDateDesc(Long contractId);
}
