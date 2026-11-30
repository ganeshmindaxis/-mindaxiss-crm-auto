package com.bizauto360.messaging.sms;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@Service
public class SmsService {

    private static final Logger log = LoggerFactory.getLogger(SmsService.class);

    private final SmsConfigRepository configRepository;
    private final SmsMessageRepository messageRepository;
    private final TenantRepository tenantRepository;

    public SmsService(
            SmsConfigRepository configRepository,
            SmsMessageRepository messageRepository,
            TenantRepository tenantRepository) {
        this.configRepository = configRepository;
        this.messageRepository = messageRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional
    public SmsConfig getConfig() {
        Long tenantId = getRequiredTenantId();
        return configRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultConfig(tenantId));
    }

    @Transactional
    public SmsConfig updateConfig(SmsConfig req) {
        Long tenantId = getRequiredTenantId();
        SmsConfig config = configRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultConfig(tenantId));

        config.setProviderName(req.getProviderName());
        if (req.getApiKey() != null && !req.getApiKey().isBlank()) {
            config.setApiKey(req.getApiKey());
        }
        config.setSenderId(req.getSenderId());
        config.setEntityId(req.getEntityId());
        config.setMockMode(req.isMockMode());

        return configRepository.save(config);
    }

    @Transactional
    public SmsMessage sendSms(String phoneNumber, String text, String dltTemplateId) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        SmsConfig config = configRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultConfig(tenantId));

        SmsMessage msg = new SmsMessage();
        msg.setTenant(tenant);
        msg.setPhoneNumber(phoneNumber);
        msg.setMessage(text);
        msg.setDltTemplateId(dltTemplateId);

        if (config.isMockMode() || config.getApiKey() == null || config.getApiKey().isBlank()) {
            log.info("[MOCK SMS] To: {}, DLT Template: {}, Message: {}", phoneNumber, dltTemplateId, text);
            msg.setStatus("SENT");
            msg.setProviderResponse("{\"status\":\"success\",\"mode\":\"MOCK\"}");
        } else {
            // Live Indian SMS Provider dispatch
            log.info("Sending live SMS to {} via provider {} (Sender: {})", phoneNumber, config.getProviderName(), config.getSenderId());
            String resp = dispatchLiveSms(config, phoneNumber, text);
            msg.setStatus(resp.contains("error") ? "FAILED" : "SENT");
            msg.setProviderResponse(resp);
        }

        return messageRepository.save(msg);
    }

    @Transactional
    public SmsMessage sendAutoSms(Tenant tenant, String phoneNumber, String text) {
        SmsConfig config = configRepository.findByTenant_Id(tenant.getId())
                .orElseGet(() -> createDefaultConfig(tenant.getId()));

        SmsMessage msg = new SmsMessage();
        msg.setTenant(tenant);
        msg.setPhoneNumber(phoneNumber);
        msg.setMessage(text);
        msg.setDltTemplateId("AUTO_CALL_REPLY");

        if (config.isMockMode() || config.getApiKey() == null || config.getApiKey().isBlank()) {
            log.info("[MOCK AUTO-SMS] To: {}, Message: {}", phoneNumber, text);
            msg.setStatus("SENT");
            msg.setProviderResponse("{\"status\":\"success\",\"mode\":\"MOCK\"}");
        } else {
            log.info("Sending live Auto-SMS to {} via provider {} (Sender: {})", phoneNumber, config.getProviderName(), config.getSenderId());
            String resp = dispatchLiveSms(config, phoneNumber, text);
            msg.setStatus(resp.contains("error") ? "FAILED" : "SENT");
            msg.setProviderResponse(resp);
        }

        return messageRepository.save(msg);
    }

    private String dispatchLiveSms(SmsConfig config, String phoneNumber, String text) {
        try {
            String cleanPhone = phoneNumber.replaceAll("[^0-9]", "");
            if (cleanPhone.length() > 10 && cleanPhone.startsWith("91")) {
                cleanPhone = cleanPhone.substring(2);
            }

            RestTemplate rest = new RestTemplate();
            String url = "https://www.fast2sms.com/dev/bulkV2?authorization=" + config.getApiKey()
                    + "&route=q&message=" + URLEncoder.encode(text, StandardCharsets.UTF_8)
                    + "&language=english&flash=0&numbers=" + cleanPhone;

            String res = rest.getForObject(url, String.class);
            log.info("Live SMS Provider response: {}", res);
            return res != null ? res : "{\"status\":\"success\"}";
        } catch (Exception ex) {
            log.error("Failed to dispatch live SMS to {}: {}", phoneNumber, ex.getMessage());
            return "{\"status\":\"error\",\"message\":\"" + ex.getMessage() + "\"}";
        }
    }

    @Transactional(readOnly = true)
    public List<SmsMessage> listMessages() {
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

    private SmsConfig createDefaultConfig(Long tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
        SmsConfig cfg = new SmsConfig();
        cfg.setTenant(tenant);
        cfg.setMockMode(true);
        cfg.setSenderId("BZAUTO");
        return configRepository.save(cfg);
    }
}
