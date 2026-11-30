package com.bizauto360.automation;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;

@RestController
@RequestMapping("/api/v1/auto-message")
public class AutoMessageController {

    private final AutoMessageService autoMessageService;

    public AutoMessageController(AutoMessageService autoMessageService) {
        this.autoMessageService = autoMessageService;
    }

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<AutoMessageConfig>> getSettings() {
        return ResponseEntity.ok(ApiResponse.success(autoMessageService.getConfig()));
    }

    @PutMapping("/settings")
    public ResponseEntity<ApiResponse<AutoMessageConfig>> updateSettings(@RequestBody AutoMessageConfig req) {
        return ResponseEntity.ok(ApiResponse.success(
                "Auto-message settings updated successfully",
                autoMessageService.updateConfig(req)
        ));
    }

    @PostMapping("/test")
    public ResponseEntity<ApiResponse<Void>> sendTestMessage(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        if (phone == null || phone.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Phone number is required"));
        }
        autoMessageService.sendTestAutoMessage(phone.trim());
        return ResponseEntity.ok(ApiResponse.success("Test auto-message dispatched successfully to " + phone, null));
    }
}
