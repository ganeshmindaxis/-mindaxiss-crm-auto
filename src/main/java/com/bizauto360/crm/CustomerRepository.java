package com.bizauto360.crm;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByTenant_Id(Long tenantId);

    Page<Customer> findByTenant_Id(Long tenantId, Pageable pageable);

    Optional<Customer> findByIdAndTenant_Id(Long id, Long tenantId);

    Optional<Customer> findByTenant_IdAndPhone(Long tenantId, String phone);

    long countByTenant_Id(Long tenantId);
}
