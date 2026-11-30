package com.bizauto360.device;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {

    List<Device> findByTenant_Id(Long tenantId);

    Optional<Device> findByIdAndTenant_Id(Long id, Long tenantId);

    Optional<Device> findByApiKeyAndStatus(String apiKey, String status);

    Optional<Device> findByTenant_IdAndDeviceIdentifier(Long tenantId, String deviceIdentifier);

    long countByTenant_Id(Long tenantId);
}
