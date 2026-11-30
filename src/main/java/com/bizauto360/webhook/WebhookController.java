package com.bizauto360.webhook;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;

@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

    private final WebhookService webhookService;

    public WebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Webhook>>> listWebhooks() {
        return ResponseEntity.ok(ApiResponse.ok(webhookService.listWebhooks()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Webhook>> registerWebhook(@RequestBody Map<String, String> req) {
        String url = req.get("endpointUrl");
        String events = req.getOrDefault("subscribedEvents", "all");

        Webhook wh = webhookService.registerWebhook(url, events);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Webhook registered", wh));
    }

    @DeleteMapping("/{webhookId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteWebhook(@PathVariable("webhookId") Long webhookId) {
        webhookService.deleteWebhook(webhookId);
        return ResponseEntity.ok(ApiResponse.ok("Webhook deleted", null));
    }
}
