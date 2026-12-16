package com.qlktx.repository;

import com.qlktx.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    Optional<Document> findByEntityTypeAndEntityId(String entityType, Long entityId);
    boolean existsByEntityTypeAndEntityId(String entityType, Long entityId);
}
