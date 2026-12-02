package com.bizauto360.ai;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> {

    List<KnowledgeDocument> findByTenant_Id(Long tenantId);

    Optional<KnowledgeDocument> findByIdAndTenant_Id(Long id, Long tenantId);

    List<KnowledgeDocument> findByTenant_IdAndSourceType(Long tenantId, String sourceType);
}
