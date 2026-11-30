package com.bizauto360.device;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;

@RestController
@RequestMapping("/api/v1/devices")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Device>>> listDevices() {
        return ResponseEntity.ok(ApiResponse.ok(deviceService.listDevices()));
    }

    @GetMapping("/ping")
    public ResponseEntity<ApiResponse<Map<String, Object>>> pingDevice(
            @RequestHeader(value = "X-Device-Api-Key", required = false) String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Missing X-Device-Api-Key header"));
        }
        Device device = deviceService.validateAndTouchDevice(apiKey);
        return ResponseEntity.ok(ApiResponse.ok("Device connected", Map.of(
                "deviceId", device.getId(),
                "deviceName", device.getDeviceName(),
                "businessName", device.getTenant().getBusinessName(),
                "status", device.getStatus()
        )));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Device>> registerDevice(@RequestBody Map<String, Object> req) {
        String identifier = (String) req.get("deviceIdentifier");
        String name = (String) req.getOrDefault("deviceName", "Android Device");
        String model = (String) req.get("deviceModel");
        String phone = (String) req.get("phoneNumber");
        String androidVersion = (String) req.get("androidVersion");
        String appVersion = (String) req.get("appVersion");
        Long userId = req.get("assignedUserId") != null ? ((Number) req.get("assignedUserId")).longValue() : null;

        Device device = deviceService.registerDevice(identifier, name, model, phone, androidVersion, appVersion, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Device registered", device));
    }

    @PatchMapping("/{deviceId}/status")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Device>> updateStatus(
            @PathVariable("deviceId") Long deviceId,
            @RequestParam("status") String status) {
        Device device = deviceService.updateDeviceStatus(deviceId, status);
        return ResponseEntity.ok(ApiResponse.ok("Status updated", device));
    }
}
