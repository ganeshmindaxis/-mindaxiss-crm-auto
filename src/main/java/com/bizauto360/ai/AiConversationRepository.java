package com.bizauto360.ai;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {

    List<AiConversation> findByTenant_IdOrderByUpdatedAtDesc(Long tenantId);

    Optional<AiConversation> findByIdAndTenant_Id(Long id, Long tenantId);
}
