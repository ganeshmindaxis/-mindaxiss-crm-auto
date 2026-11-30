package com.bizauto360.crm;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByTenant_Id(Long tenantId);

    Optional<Task> findByIdAndTenant_Id(Long id, Long tenantId);

    List<Task> findByTenant_IdAndAssignedUser_Id(Long tenantId, Long assignedUserId);

    long countByTenant_Id(Long tenantId);

    long countByTenant_IdAndStatus(Long tenantId, String status);
}
