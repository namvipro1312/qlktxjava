package com.qlktx.repository;

import com.qlktx.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceCode(String invoiceCode);
    List<Invoice> findAllByOrderByIssuedAtDesc();
    List<Invoice> findByContractStudentIdOrderByIssuedAtDesc(Long studentId);
    List<Invoice> findByContractIdOrderByIssuedAtDesc(Long contractId);
}
