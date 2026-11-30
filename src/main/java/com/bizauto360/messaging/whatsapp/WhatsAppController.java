package com.bizauto360.messaging.whatsapp;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.response.ApiResponse;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@RestController
@RequestMapping("/api/v1/whatsapp")
public class WhatsAppController {

    private final WhatsAppService whatsAppService;
    private final TenantRepository tenantRepository;

    public WhatsAppController(WhatsAppService whatsAppService, TenantRepository tenantRepository) {
        this.whatsAppService = whatsAppService;
        this.tenantRepository = tenantRepository;
    }

    @GetMapping("/config")
    public ResponseEntity<ApiResponse<WhatsAppConfig>> getConfig() {
        return ResponseEntity.ok(ApiResponse.ok(whatsAppService.getConfig()));
    }

    @PutMapping("/config")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<WhatsAppConfig>> updateConfig(@RequestBody WhatsAppConfig config) {
        return ResponseEntity.ok(ApiResponse.ok("WhatsApp settings updated", whatsAppService.updateConfig(config)));
    }

    @PostMapping("/send")
    public ResponseEntity<ApiResponse<WhatsAppMessage>> sendMessage(@RequestBody Map<String, String> req) {
        String phone = req.get("recipientPhone");
        String type = req.getOrDefault("messageType", "TEMPLATE");
        String template = req.get("templateName");
        String content = req.get("content");

        WhatsAppMessage msg = whatsAppService.sendMessage(phone, type, template, content);
        return ResponseEntity.ok(ApiResponse.ok("WhatsApp message processed", msg));
    }

    @GetMapping("/messages")
    public ResponseEntity<ApiResponse<List<WhatsAppMessage>>> listMessages() {
        return ResponseEntity.ok(ApiResponse.ok(whatsAppService.listMessages()));
    }

    /**
     * 2-Way WhatsApp AI Auto-Chat Simulator Endpoint:
     * Simulates a customer sending a WhatsApp message and returns the Groq Cloud AI response.
     */
    @PostMapping("/simulate-incoming")
    public ResponseEntity<ApiResponse<Map<String, Object>>> simulateIncomingMessage(@RequestBody Map<String, String> req) {
        String phone = req.getOrDefault("phone", "+919322300446");
        String message = req.get("message");
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Message text is required"));
        }

        Long tenantId = TenantContext.getTenantId();
        Tenant tenant;
        if (tenantId != null) {
            tenant = tenantRepository.findById(tenantId).orElseGet(() -> tenantRepository.findAll().get(0));
        } else {
            tenant = tenantRepository.findAll().get(0);
        }

        WhatsAppMessage aiReply = whatsAppService.processIncomingCustomerMessage(tenant, phone, message);

        Map<String, Object> data = new HashMap<>();
        data.put("customerPhone", phone);
        data.put("incomingMessage", message);
        data.put("aiReply", aiReply.getContent());
        data.put("status", aiReply.getStatus());
        data.put("messageId", aiReply.getWhatsappMessageId());

        return ResponseEntity.ok(ApiResponse.ok("2-Way WhatsApp AI Reply generated", data));
    }

    @GetMapping("/qr-gateway/status")
    public ResponseEntity<ApiResponse<Map<?, ?>>> getQrGatewayStatus() {
        return ResponseEntity.ok(ApiResponse.ok(whatsAppService.getQrGatewayStatus()));
    }

    @PostMapping("/qr-gateway/logout")
    public ResponseEntity<ApiResponse<Map<?, ?>>> logoutQrGateway() {
        return ResponseEntity.ok(ApiResponse.ok("Gateway session logged out", whatsAppService.logoutQrGateway()));
    }

    // Webhook verification endpoint for Meta
    @GetMapping("/webhook")
    public ResponseEntity<String> verifyWebhook(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String token,
            @RequestParam(name = "hub.challenge", required = false) String challenge) {

        if ("subscribe".equals(mode)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.badRequest().body("Failed verification");
    }

    // Webhook message reception from Meta Cloud API
    @PostMapping("/webhook")
    public ResponseEntity<String> receiveWebhook(@RequestBody Map<String, Object> payload) {
        try {
            if (payload.containsKey("entry")) {
                List<?> entryList = (List<?>) payload.get("entry");
                for (Object entryObj : entryList) {
                    Map<?, ?> entry = (Map<?, ?>) entryObj;
                    List<?> changes = (List<?>) entry.get("changes");
                    for (Object changeObj : changes) {
                        Map<?, ?> change = (Map<?, ?>) changeObj;
                        Map<?, ?> val = (Map<?, ?>) change.get("value");
                        if (val != null && val.containsKey("messages")) {
                            List<?> messages = (List<?>) val.get("messages");
                            for (Object msgObj : messages) {
                                Map<?, ?> msg = (Map<?, ?>) msgObj;
                                String from = (String) msg.get("from");
                                Map<?, ?> text = (Map<?, ?>) msg.get("text");
                                String body = text != null ? (String) text.get("body") : "";

                                if (from != null && body != null && !body.isBlank()) {
                                    Tenant tenant = tenantRepository.findAll().get(0);
                                    whatsAppService.processIncomingCustomerMessage(tenant, from, body);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            // Keep 200 OK for webhook receiver
        }
        return ResponseEntity.ok("EVENT_RECEIVED");
    }
}
