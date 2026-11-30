package com.bizauto360.device;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;
import com.bizauto360.user.User;
import com.bizauto360.user.UserRepository;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    public DeviceService(
            DeviceRepository deviceRepository,
            TenantRepository tenantRepository,
            UserRepository userRepository) {
        this.deviceRepository = deviceRepository;
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Device> listDevices() {
        Long tenantId = getRequiredTenantId();
        return deviceRepository.findByTenant_Id(tenantId);
    }

    @Transactional
    public Device registerDevice(String deviceIdentifier, String deviceName, String model, String androidVersion, String appVersion, Long assignedUserId) {
        return registerDevice(deviceIdentifier, deviceName, model, null, androidVersion, appVersion, assignedUserId);
    }

    @Transactional
    public Device registerDevice(String deviceIdentifier, String deviceName, String model, String phoneNumber, String androidVersion, String appVersion, Long assignedUserId) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        if (deviceIdentifier == null || deviceIdentifier.isBlank()) {
            deviceIdentifier = "dev_" + UUID.randomUUID().toString().substring(0, 8);
        }

        Device device = deviceRepository.findByTenant_IdAndDeviceIdentifier(tenantId, deviceIdentifier)
                .orElse(new Device());

        device.setTenant(tenant);
        device.setDeviceIdentifier(deviceIdentifier);
        device.setDeviceName(deviceName != null && !deviceName.isBlank() ? deviceName : "Android Companion");
        device.setDeviceModel(model);
        device.setPhoneNumber(phoneNumber);
        device.setAndroidVersion(androidVersion);
        device.setAppVersion(appVersion);
        device.setStatus("ACTIVE");
        device.setLastSyncAt(LocalDateTime.now());

        if (device.getApiKey() == null) {
            device.setApiKey("dev_" + UUID.randomUUID().toString().replace("-", ""));
        }

        if (assignedUserId != null) {
            userRepository.findByIdAndTenant_Id(assignedUserId, tenantId)
                    .ifPresent(device::setAssignedUser);
        }

        return deviceRepository.save(device);
    }

    @Transactional
    public Device validateAndTouchDevice(String apiKey) {
        Device device = deviceRepository.findByApiKeyAndStatus(apiKey, "ACTIVE")
                .orElseThrow(() -> new UnauthorizedException("Invalid or inactive device API key"));
        device.setLastSyncAt(LocalDateTime.now());
        return deviceRepository.save(device);
    }

    @Transactional
    public Device updateDeviceStatus(Long deviceId, String status) {
        Long tenantId = getRequiredTenantId();
        Device device = deviceRepository.findByIdAndTenant_Id(deviceId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));
        device.setStatus(status);
        return deviceRepository.save(device);
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }
}
