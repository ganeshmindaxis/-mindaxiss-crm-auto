package com.bizauto360.messaging.sms;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;

@RestController
@RequestMapping("/api/v1/sms")
public class SmsController {

    private final SmsService smsService;

    public SmsController(SmsService smsService) {
        this.smsService = smsService;
    }

    @GetMapping("/config")
    public ResponseEntity<ApiResponse<SmsConfig>> getConfig() {
        return ResponseEntity.ok(ApiResponse.ok(smsService.getConfig()));
    }

    @PutMapping("/config")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<SmsConfig>> updateConfig(@RequestBody SmsConfig config) {
        return ResponseEntity.ok(ApiResponse.ok("SMS settings updated", smsService.updateConfig(config)));
    }

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<SmsMessage>> sendSms(@RequestBody Map<String, String> req) {
        String phone = req.get("phoneNumber");
        String message = req.get("message");
        String dltTemplateId = req.get("dltTemplateId");

        SmsMessage msg = smsService.sendSms(phone, message, dltTemplateId);
        return ResponseEntity.ok(ApiResponse.ok("SMS dispatched", msg));
    }

    @GetMapping("/messages")
    public ResponseEntity<ApiResponse<List<SmsMessage>>> listMessages() {
        return ResponseEntity.ok(ApiResponse.ok(smsService.listMessages()));
    }
}
