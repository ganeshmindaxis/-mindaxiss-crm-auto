package com.bizauto360.user;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByTenant_IdAndEmail(Long tenantId, String email);

    boolean existsByTenant_IdAndEmail(Long tenantId, String email);

    List<User> findByTenant_Id(Long tenantId);

    Optional<User> findByIdAndTenant_Id(Long id, Long tenantId);
}
