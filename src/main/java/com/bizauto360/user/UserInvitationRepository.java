package com.bizauto360.user;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserInvitationRepository extends JpaRepository<UserInvitation, Long> {

    Optional<UserInvitation> findByTokenAndAcceptedFalse(String token);

    List<UserInvitation> findByTenant_Id(Long tenantId);

    boolean existsByTenant_IdAndEmailAndAcceptedFalse(Long tenantId, String email);
}
