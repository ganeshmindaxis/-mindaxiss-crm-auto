package com.bizauto360.business;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {

    List<Branch> findByTenant_Id(Long tenantId);

    Optional<Branch> findByIdAndTenant_Id(Long id, Long tenantId);
}
