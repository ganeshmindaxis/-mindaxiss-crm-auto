package com.bizauto360.business;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    List<Department> findByTenant_Id(Long tenantId);

    Optional<Department> findByIdAndTenant_Id(Long id, Long tenantId);
}
