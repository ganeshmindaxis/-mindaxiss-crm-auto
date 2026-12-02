package com.bizauto360.messaging.whatsapp;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.bizauto360.ai.AiService;
import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@Service
public class WhatsAppService {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppService.class);

    private final WhatsAppConfigRepository configRepository;
    private final WhatsAppMessageRepository messageRepository;
    private final TenantRepository tenantRepository;
    private final AiService aiService;

    @Value("${app.whatsapp.gateway-url:http://127.0.0.1:3001}")
    private String gatewayUrl;

    public WhatsAppService(
            WhatsAppConfigRepository configRepository,
            WhatsAppMessageRepository messageRepository,
            TenantRepository tenantRepository,
            AiService aiService) {
        this.configRepository = configRepository;
        this.messageRepository = messageRepository;
        this.tenantRepository = tenantRepository;
        this.aiService = aiService;
    }

    @Transactional
    public WhatsAppConfig getConfig() {
        Long tenantId = getRequiredTenantId();
        return configRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultConfig(tenantId));
    }

    @Transactional
    public WhatsAppConfig updateConfig(WhatsAppConfig req) {
        Long tenantId = getRequiredTenantId();
        WhatsAppConfig config = configRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultConfig(tenantId));

        config.setPhoneNumberId(req.getPhoneNumberId());
        config.setWabaId(req.getWabaId());
        if (req.getAccessToken() != null && !req.getAccessToken().isBlank()) {
            config.setAccessToken(req.getAccessToken());
        }
        config.setWebhookVerifyToken(req.getWebhookVerifyToken());
        config.setActive(req.isActive());
        config.setMockMode(req.isMockMode());

        return configRepository.save(config);
    }

    @Transactional
    public WhatsAppMessage sendMessage(String recipientPhone, String messageType, String templateName, String content) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        WhatsAppConfig config = configRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultConfig(tenantId));

        WhatsAppMessage msg = new WhatsAppMessage();
        msg.setTenant(tenant);
        msg.setRecipientPhone(recipientPhone);
        msg.setMessageType(messageType);
        msg.setTemplateName(templateName);
        msg.setContent(content);

        // Try Option 2: Local WhatsApp Web QR Gateway (Zero API Cost)
        String webGatewayMsgId = dispatchWhatsAppWebGateway(recipientPhone, content);
        if (webGatewayMsgId != null && !webGatewayMsgId.isBlank()) {
            log.info("[WHATSAPP WEB QR GATEWAY] Message dispatched to {}: id={}", recipientPhone, webGatewayMsgId);
            msg.setStatus("DELIVERED");
            msg.setWhatsappMessageId("wamid.webqr_" + webGatewayMsgId);
            return messageRepository.save(msg);
        }

        if (config.isMockMode() || config.getAccessToken() == null || config.getAccessToken().isBlank()) {
            log.info("[MOCK MODE] WhatsApp message to {}: Template: {}, Content: {}", recipientPhone, templateName, content);
            msg.setStatus("DELIVERED");
            msg.setWhatsappMessageId("wamid.mock_" + UUID.randomUUID().toString());
        } else {
            // Live Meta WhatsApp Cloud API integration
            log.info("Sending live Meta WhatsApp message to {} via PhoneNumberId {}", recipientPhone, config.getPhoneNumberId());
            String wamid = dispatchMetaCloudApi(config, recipientPhone, content);
            msg.setStatus(wamid.contains("failed") ? "FAILED" : "SENT");
            msg.setWhatsappMessageId(wamid);
        }

        return messageRepository.save(msg);
    }

    @Transactional
    public WhatsAppMessage sendAutoMessage(Tenant tenant, String recipientPhone, String content) {
        WhatsAppConfig config = configRepository.findByTenant_Id(tenant.getId())
                .orElseGet(() -> createDefaultConfig(tenant.getId()));

        WhatsAppMessage msg = new WhatsAppMessage();
        msg.setTenant(tenant);
        msg.setRecipientPhone(recipientPhone);
        msg.setMessageType("AUTO_MESSAGE");
        msg.setTemplateName("after_call_auto_reply");
        msg.setContent(content);

        // Try Option 2: Local WhatsApp Web QR Gateway (Zero API Cost)
        String webGatewayMsgId = dispatchWhatsAppWebGateway(recipientPhone, content);
        if (webGatewayMsgId != null && !webGatewayMsgId.isBlank()) {
            log.info("[WHATSAPP WEB QR GATEWAY AUTO-REPLY] Message dispatched to {}: id={}", recipientPhone, webGatewayMsgId);
            msg.setStatus("DELIVERED");
            msg.setWhatsappMessageId("wamid.webqr_" + webGatewayMsgId);
            return messageRepository.save(msg);
        }

        if (config.isMockMode() || config.getAccessToken() == null || config.getAccessToken().isBlank()) {
            log.info("[MOCK MODE AUTO-MESSAGE] WhatsApp to {}: {}", recipientPhone, content);
            msg.setStatus("DELIVERED");
            msg.setWhatsappMessageId("wamid.mock_" + UUID.randomUUID().toString());
        } else {
            log.info("Sending live Meta WhatsApp auto-message to {} via PhoneNumberId {}", recipientPhone, config.getPhoneNumberId());
            String wamid = dispatchMetaCloudApi(config, recipientPhone, content);
            msg.setStatus(wamid.contains("failed") ? "FAILED" : "SENT");
            msg.setWhatsappMessageId(wamid);
        }

        return messageRepository.save(msg);
    }

    private String dispatchMetaCloudApi(WhatsAppConfig config, String recipientPhone, String content) {
        try {
            String cleanPhone = recipientPhone.replaceAll("[^0-9]", "");
            if (cleanPhone.length() == 10) {
                cleanPhone = "91" + cleanPhone; // Default to India country code
            }

            String url = "https://graph.facebook.com/v18.0/" + config.getPhoneNumberId() + "/messages";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(config.getAccessToken());

            Map<String, Object> textObj = new HashMap<>();
            textObj.put("preview_url", true);
            textObj.put("body", content);

            Map<String, Object> body = new HashMap<>();
            body.put("messaging_product", "whatsapp");
            body.put("recipient_type", "individual");
            body.put("to", cleanPhone);
            body.put("type", "text");
            body.put("text", textObj);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            RestTemplate rest = new RestTemplate();
            Map<?, ?> res = rest.postForObject(url, entity, Map.class);
            log.info("Live Meta WhatsApp response: {}", res);
            return "wamid.live_" + UUID.randomUUID().toString();
        } catch (Exception ex) {
            log.error("Failed to dispatch live Meta WhatsApp to {}: {}", recipientPhone, ex.getMessage());
            return "wamid.failed_" + UUID.randomUUID().toString();
        }
    }

    @Transactional
    public WhatsAppMessage processIncomingCustomerMessage(Tenant tenant, String customerPhone, String incomingText) {
        // 1. Record incoming customer message
        WhatsAppMessage incomingMsg = new WhatsAppMessage();
        incomingMsg.setTenant(tenant);
        incomingMsg.setRecipientPhone(customerPhone);
        incomingMsg.setMessageType("INCOMING");
        incomingMsg.setContent(incomingText);
        incomingMsg.setStatus("RECEIVED");
        incomingMsg.setWhatsappMessageId("wamid.in_" + UUID.randomUUID().toString());
        messageRepository.save(incomingMsg);

        // 2. Generate AI reply using business knowledge documents & Groq Cloud AI
        String aiReply = aiService.generateCustomerWhatsAppReply(tenant, customerPhone, incomingText);

        // 3. Dispatch AI response back to customer on WhatsApp
        WhatsAppMessage replyMsg = new WhatsAppMessage();
        replyMsg.setTenant(tenant);
        replyMsg.setRecipientPhone(customerPhone);
        replyMsg.setMessageType("AI_ASSISTANT_REPLY");
        replyMsg.setContent(aiReply);

        WhatsAppConfig config = configRepository.findByTenant_Id(tenant.getId())
                .orElseGet(() -> createDefaultConfig(tenant.getId()));

        // Try Option 2: Local WhatsApp Web QR Gateway (Zero API Cost)
        String webGatewayMsgId = dispatchWhatsAppWebGateway(customerPhone, aiReply);
        if (webGatewayMsgId != null && !webGatewayMsgId.isBlank()) {
            replyMsg.setStatus("DELIVERED");
            replyMsg.setWhatsappMessageId("wamid.webqr_ai_" + webGatewayMsgId);
            return messageRepository.save(replyMsg);
        }

        if (config.isMockMode() || config.getAccessToken() == null || config.getAccessToken().isBlank()) {
            log.info("[2-WAY MOCK WHATSAPP AI] Reply to {}: {}", customerPhone, aiReply);
            replyMsg.setStatus("DELIVERED");
            replyMsg.setWhatsappMessageId("wamid.mock_ai_" + UUID.randomUUID().toString());
        } else {
            log.info("[2-WAY LIVE WHATSAPP AI] Sending live reply to {}: {}", customerPhone, aiReply);
            String wamid = dispatchMetaCloudApi(config, customerPhone, aiReply);
            replyMsg.setStatus(wamid.contains("failed") ? "FAILED" : "SENT");
            replyMsg.setWhatsappMessageId(wamid);
        }

        return messageRepository.save(replyMsg);
    }

    @Transactional(readOnly = true)
    public List<WhatsAppMessage> listMessages() {
        Long tenantId = getRequiredTenantId();
        return messageRepository.findByTenant_IdOrderByCreatedAtDesc(tenantId);
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }

    private WhatsAppConfig createDefaultConfig(Long tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
        WhatsAppConfig cfg = new WhatsAppConfig();
        cfg.setTenant(tenant);
        cfg.setMockMode(true);
        cfg.setActive(false);
        return configRepository.save(cfg);
    }

    private RestTemplate createGatewayRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(8000);
        return new RestTemplate(factory);
    }

    public String dispatchWhatsAppWebGateway(String recipientPhone, String content) {
        try {
            RestTemplate rest = createGatewayRestTemplate();
            Map<?, ?> statusRes = null;
            for (int attempt = 0; attempt < 4; attempt++) {
                try {
                    statusRes = rest.getForObject(gatewayUrl + "/status", Map.class);
                } catch (Exception ignored) {
                    statusRes = null;
                }
                String status = statusRes != null ? String.valueOf(statusRes.get("status")) : "OFFLINE";
                if ("CONNECTED".equals(status) || "SCAN_QR".equals(status)) {
                    break;
                }
                // Gateway may still be restoring its persistent TiDB session right after container boot
                Thread.sleep(2000);
            }
            if (statusRes != null && "CONNECTED".equals(statusRes.get("status"))) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                Map<String, String> body = new HashMap<>();
                body.put("phone", recipientPhone);
                body.put("message", content);
                HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);
                Map<?, ?> sendRes = rest.postForObject(gatewayUrl + "/send", entity, Map.class);
                if (sendRes != null && Boolean.TRUE.equals(sendRes.get("success"))) {
                    log.info("[WHATSAPP WEB QR GATEWAY] Message successfully delivered to {}", recipientPhone);
                    return String.valueOf(sendRes.get("messageId"));
                }
            }
        } catch (Exception ex) {
            log.warn("WhatsApp Web Gateway offline or unreachable: {}", ex.getMessage());
        }
        return null;
    }

    public Map<?, ?> getQrGatewayStatus() {
        try {
            RestTemplate rest = createGatewayRestTemplate();
            return rest.getForObject(gatewayUrl + "/status", Map.class);
        } catch (Exception ex) {
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("status", "GATEWAY_OFFLINE");
            fallback.put("error", ex.getMessage());
            return fallback;
        }
    }

    public Map<?, ?> logoutQrGateway() {
        try {
            RestTemplate rest = createGatewayRestTemplate();
            return rest.postForObject(gatewayUrl + "/logout", null, Map.class);
        } catch (Exception ex) {
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("status", "ERROR");
            fallback.put("error", ex.getMessage());
            return fallback;
        }
    }
}
