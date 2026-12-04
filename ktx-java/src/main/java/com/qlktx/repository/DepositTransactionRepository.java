package com.qlktx.repository;

import com.qlktx.entity.DepositTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DepositTransactionRepository extends JpaRepository<DepositTransaction, Long> {
    List<DepositTransaction> findByContractId(Long contractId);
    List<DepositTransaction> findAllByOrderByTransactionDateDesc();
}
