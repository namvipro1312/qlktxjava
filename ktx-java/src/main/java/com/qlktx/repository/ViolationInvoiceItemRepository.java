package com.qlktx.repository;

import com.qlktx.entity.ViolationInvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViolationInvoiceItemRepository extends JpaRepository<ViolationInvoiceItem, Long> {
}
