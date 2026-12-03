package com.bizauto360.automation;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.ai.KnowledgeDocument;
import com.bizauto360.ai.KnowledgeDocumentRepository;
import com.bizauto360.business.Business;
import com.bizauto360.business.BusinessRepository;
import com.bizauto360.call.CallEvent;
import com.bizauto360.call.CallEventRepository;
import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.crm.Customer;
import com.bizauto360.crm.CustomerRepository;
import com.bizauto360.messaging.sms.SmsService;
import com.bizauto360.messaging.whatsapp.WhatsAppService;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@Service
public class AutoMessageService {

    private static final Logger log = LoggerFactory.getLogger(AutoMessageService.class);
    private static final ZoneId INDIA_ZONE = ZoneId.of("Asia/Kolkata");

    private final AutoMessageConfigRepository configRepository;
    private final TenantRepository tenantRepository;
    private final CallEventRepository callEventRepository;
    private final WhatsAppService whatsAppService;
    private final SmsService smsService;
    private final AutomationExecutionRepository executionRepository;
    private final CustomerRepository customerRepository;
    private final BusinessRepository businessRepository;
    private final KnowledgeDocumentRepository knowledgeDocumentRepository;

    @Value("${app.public-base-url:https://mindaxiss-crm-auto.onrender.com}")
    private String publicBaseUrl;

    public AutoMessageService(
            AutoMessageConfigRepository configRepository,
            TenantRepository tenantRepository,
            CallEventRepository callEventRepository,
            WhatsAppService whatsAppService,
            SmsService smsService,
            AutomationExecutionRepository executionRepository,
            CustomerRepository customerRepository,
            BusinessRepository businessRepository,
            KnowledgeDocumentRepository knowledgeDocumentRepository) {
        this.configRepository = configRepository;
        this.tenantRepository = tenantRepository;
        this.callEventRepository = callEventRepository;
        this.whatsAppService = whatsAppService;
        this.smsService = smsService;
        this.executionRepository = executionRepository;
        this.customerRepository = customerRepository;
        this.businessRepository = businessRepository;
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
    }

    @Transactional
    public AutoMessageConfig getConfig() {
        Long tenantId = getRequiredTenantId();
        AutoMessageConfig cfg = configRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultConfig(tenantId));
        if (isBlankOrPlaceholder(cfg.getWebsiteUrl())) {
            String resolved = resolveSyncedWebsite(tenantId);
            if (resolved != null) {
                cfg.setWebsiteUrl(resolved);
            }
        }
        return cfg;
    }

    @Transactional
    public AutoMessageConfig updateConfig(AutoMessageConfig req) {
        Long tenantId = getRequiredTenantId();
        AutoMessageConfig config = configRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultConfig(tenantId));

        config.setEnabled(req.isEnabled());
        config.setIncomingEnabled(req.isIncomingEnabled());
        config.setOutgoingEnabled(req.isOutgoingEnabled());
        config.setMissedEnabled(req.isMissedEnabled());
        config.setPreferredChannel(req.getPreferredChannel() != null ? req.getPreferredChannel() : "WHATSAPP");
        config.setMissedCallTemplate(req.getMissedCallTemplate());
        config.setIncomingCallTemplate(req.getIncomingCallTemplate());
        config.setOutgoingCallTemplate(req.getOutgoingCallTemplate());
        config.setOffHoursTemplate(req.getOffHoursTemplate());
        config.setDigitalCardEnabled(req.isDigitalCardEnabled());
        config.setGoogleReviewLink(req.getGoogleReviewLink());
        config.setCatalogPdfUrl(req.getCatalogPdfUrl());
        config.setWebsiteUrl(req.getWebsiteUrl());
        config.setRepeatIntervalHours(req.getRepeatIntervalHours());
        config.setBusinessHoursStart(req.getBusinessHoursStart());
        config.setBusinessHoursEnd(req.getBusinessHoursEnd());
        config.setBusinessDays(req.getBusinessDays());
        config.setBlockedNumbers(req.getBlockedNumbers());

        return configRepository.save(config);
    }

    /**
     * Resolves the customized SMS text for after-call SIM dispatch by the companion app.
     */
    @Transactional(readOnly = true)
    public String resolveAutoReplyText(CallEvent event) {
        if (event == null || event.getTenant() == null) return null;
        Tenant tenant = event.getTenant();
        Long tenantId = tenant.getId();

        Optional<AutoMessageConfig> cfgOpt = configRepository.findByTenant_Id(tenantId);
        if (cfgOpt.isEmpty()) return null;
        AutoMessageConfig cfg = cfgOpt.get();

        if (!cfg.isEnabled()) return null;

        String channel = cfg.getPreferredChannel() != null ? cfg.getPreferredChannel().toUpperCase() : "WHATSAPP";
        if (!("SMS".equals(channel) || "BOTH".equals(channel))) {
            return null;
        }

        String callType = event.getCallType() != null ? event.getCallType().toUpperCase() : "INCOMING";
        boolean triggerAllowed = false;
        if ("MISSED".equals(callType) && cfg.isMissedEnabled()) {
            triggerAllowed = true;
        } else if ("INCOMING".equals(callType) && cfg.isIncomingEnabled()) {
            triggerAllowed = true;
        } else if ("OUTGOING".equals(callType) && cfg.isOutgoingEnabled()) {
            triggerAllowed = true;
        }

        if (!triggerAllowed) return null;

        String phone = event.getPhoneNumber();
        if (phone == null || phone.isBlank()) return null;

        if (isNumberBlocked(phone, cfg.getBlockedNumbers())) return null;

        String customerName = "there";
        Optional<Customer> customerOpt = customerRepository.findByTenant_IdAndPhone(tenantId, phone);
        if (customerOpt.isPresent()) {
            Customer c = customerOpt.get();
            if (c.getName() != null && !c.getName().isBlank()) {
                customerName = c.getName();
            }
        }

        boolean isWithinHours = isWithinBusinessHours(cfg);
        String templateText;

        if (!isWithinHours && cfg.getOffHoursTemplate() != null && !cfg.getOffHoursTemplate().isBlank()) {
            templateText = cfg.getOffHoursTemplate();
        } else {
            if ("MISSED".equals(callType)) {
                templateText = cfg.getMissedCallTemplate();
            } else if ("OUTGOING".equals(callType)) {
                templateText = cfg.getOutgoingCallTemplate();
            } else {
                templateText = cfg.getIncomingCallTemplate();
            }
        }

        if (templateText == null || templateText.isBlank()) {
            templateText = "Thank you for contacting {BUSINESS_NAME}! Visit our website: {CARD_LINK}";
        }

        return formatTemplate(templateText, tenant, cfg, customerName);
    }

    /**
     * Core After-Call Auto-Messaging Trigger (ConnectIt-style automation)
     */
    @Transactional
    public void processAfterCallEvent(CallEvent event) {
        if (event == null || event.getTenant() == null) return;
        Long tenantId = event.getTenant().getId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        AutoMessageConfig cfg = configRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultConfig(tenantId));

        if (!cfg.isEnabled()) {
            log.info("Auto-message disabled for tenant {}", tenantId);
            return;
        }

        String callType = event.getCallType() != null ? event.getCallType().toUpperCase() : "INCOMING";
        boolean triggerAllowed = false;
        if ("MISSED".equals(callType) && cfg.isMissedEnabled()) {
            triggerAllowed = true;
        } else if ("INCOMING".equals(callType) && cfg.isIncomingEnabled()) {
            triggerAllowed = true;
        } else if ("OUTGOING".equals(callType) && cfg.isOutgoingEnabled()) {
            triggerAllowed = true;
        }

        if (!triggerAllowed) {
            log.info("Auto-message not enabled for callType {} on tenant {}", callType, tenantId);
            return;
        }

        String phone = event.getPhoneNumber();
        if (phone == null || phone.isBlank()) return;

        // 1. Anti-Spam: Blocked Numbers Check
        if (isNumberBlocked(phone, cfg.getBlockedNumbers())) {
            log.info("Caller {} is in blocked/excluded list for tenant {}", phone, tenantId);
            return;
        }

        // 2. Anti-Spam: Repeat Gap Control (e.g. 24h gap) — exclude the current call event ID
        if (cfg.getRepeatIntervalHours() > 0 && event.getId() != null) {
            LocalDateTime threshold = LocalDateTime.now().minusHours(cfg.getRepeatIntervalHours());
            boolean recentFollowUp = callEventRepository.existsByTenant_IdAndPhoneNumberAndFollowupCreatedTrueAndCallTimestampAfterAndIdNot(
                    tenantId, phone, threshold, event.getId());
            if (recentFollowUp) {
                log.info("Anti-spam active: Auto-message already sent to {} within last {} hours", phone, cfg.getRepeatIntervalHours());
                return;
            }
        }

        // 3. Resolve Customer & Template
        String customerName = "there";
        Optional<Customer> customerOpt = customerRepository.findByTenant_IdAndPhone(tenantId, phone);
        if (customerOpt.isPresent()) {
            Customer c = customerOpt.get();
            if (c.getName() != null && !c.getName().isBlank()) {
                customerName = c.getName();
            }
        }

        boolean isWithinHours = isWithinBusinessHours(cfg);
        String templateText;

        if (!isWithinHours && cfg.getOffHoursTemplate() != null && !cfg.getOffHoursTemplate().isBlank()) {
            templateText = cfg.getOffHoursTemplate();
        } else {
            if ("MISSED".equals(callType)) {
                templateText = cfg.getMissedCallTemplate();
            } else if ("OUTGOING".equals(callType)) {
                templateText = cfg.getOutgoingCallTemplate();
            } else {
                templateText = cfg.getIncomingCallTemplate();
            }
        }

        if (templateText == null || templateText.isBlank()) {
            templateText = "Thank you for contacting {BUSINESS_NAME}! Visit our website: {CARD_LINK}";
        }

        // 4. Merge tags (uses client's live synced website URL when present)
        String finalMessage = formatTemplate(templateText, tenant, cfg, customerName);

        // 5. Dispatch via configured channel
        String channel = cfg.getPreferredChannel() != null ? cfg.getPreferredChannel().toUpperCase() : "WHATSAPP";
        try {
            if ("WHATSAPP".equals(channel) || "BOTH".equals(channel)) {
                whatsAppService.sendAutoMessage(tenant, phone, finalMessage);
            }
            if ("SMS".equals(channel) || "BOTH".equals(channel)) {
                smsService.sendAutoSms(tenant, phone, finalMessage);
            }

            event.setAutoFollowUpSent(true);

            // Log execution safely
            try {
                AutomationExecution exec = new AutomationExecution();
                exec.setTenant(tenant);
                exec.setTriggerEvent("AFTER_CALL_" + callType);
                exec.setStatus("SUCCESS");
                exec.setExecutionLog("Delivered after-call auto-message to " + phone + " via " + channel);
                executionRepository.save(exec);
            } catch (Exception execEx) {
                log.warn("Could not record automation execution: {}", execEx.getMessage());
            }

        } catch (Exception ex) {
            log.error("Failed to dispatch auto-message to {}", phone, ex);
        }
    }

    @Transactional
    public void sendTestAutoMessage(String testPhone) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        AutoMessageConfig cfg = getConfig();
        String channel = cfg.getPreferredChannel() != null ? cfg.getPreferredChannel().toUpperCase() : "WHATSAPP";
        String template = cfg.getMissedCallTemplate();
        if (template == null || template.isBlank()) {
            template = "Hello {NAME}! Thank you for reaching out to {BUSINESS_NAME}. Visit our website: {CARD_LINK}";
        }
        String msg = formatTemplate(template, tenant, cfg, "Valued Customer");

        if ("WHATSAPP".equals(channel) || "BOTH".equals(channel)) {
            whatsAppService.sendAutoMessage(tenant, testPhone, msg);
        }
        if ("SMS".equals(channel) || "BOTH".equals(channel)) {
            smsService.sendAutoSms(tenant, testPhone, msg);
        }
    }

    private String formatTemplate(String templateText, Tenant tenant, AutoMessageConfig cfg, String customerName) {
        String primaryLink = resolvePrimaryLink(tenant, cfg);
        String hoursStr = (cfg.getBusinessHoursStart() != null ? cfg.getBusinessHoursStart() : "09:00")
                + " - " + (cfg.getBusinessHoursEnd() != null ? cfg.getBusinessHoursEnd() : "19:00");

        return templateText
                .replace("{NAME}", customerName)
                .replace("{BUSINESS_NAME}", tenant.getBusinessName())
                .replace("{CARD_LINK}", primaryLink)
                .replace("{WEBSITE_LINK}", primaryLink)
                .replace("{REVIEW_LINK}", cfg.getGoogleReviewLink() != null && !cfg.getGoogleReviewLink().isBlank()
                        ? cfg.getGoogleReviewLink() : primaryLink)
                .replace("{CATALOG_LINK}", cfg.getCatalogPdfUrl() != null && !cfg.getCatalogPdfUrl().isBlank()
                        ? cfg.getCatalogPdfUrl() : primaryLink)
                .replace("{HOURS}", hoursStr);
    }

    private String resolvePrimaryLink(Tenant tenant, AutoMessageConfig cfg) {
        if (cfg != null && !isBlankOrPlaceholder(cfg.getWebsiteUrl())) {
            return cfg.getWebsiteUrl().trim();
        }
        String synced = resolveSyncedWebsite(tenant.getId());
        if (synced != null) {
            return synced;
        }
        return publicBaseUrl + "/c/" + tenant.getSlug();
    }

    private String resolveSyncedWebsite(Long tenantId) {
        Optional<Business> bizOpt = businessRepository.findByTenant_Id(tenantId);
        if (bizOpt.isPresent() && !isBlankOrPlaceholder(bizOpt.get().getWebsite())) {
            return bizOpt.get().getWebsite().trim();
        }
        List<KnowledgeDocument> websiteDocs = knowledgeDocumentRepository.findByTenant_IdAndSourceType(tenantId, "WEBSITE");
        for (KnowledgeDocument doc : websiteDocs) {
            if (doc.getTitle() != null && doc.getTitle().startsWith("Live Website: ")) {
                String url = doc.getTitle().substring("Live Website: ".length()).trim();
                if (!url.isBlank()) {
                    return url;
                }
            }
        }
        return null;
    }

    private boolean isBlankOrPlaceholder(String url) {
        return url == null || url.isBlank() || url.contains("mycompany.com");
    }

    private boolean isNumberBlocked(String phone, String blockedNumbersStr) {
        if (blockedNumbersStr == null || blockedNumbersStr.isBlank()) return false;
        String cleanPhone = phone.replaceAll("[^0-9]", "");
        String[] list = blockedNumbersStr.split("[,;\\n]+");
        for (String b : list) {
            String cleanB = b.replaceAll("[^0-9]", "");
            if (!cleanB.isEmpty() && cleanPhone.endsWith(cleanB)) {
                return true;
            }
        }
        return false;
    }

    private boolean isWithinBusinessHours(AutoMessageConfig cfg) {
        try {
            LocalDateTime now = LocalDateTime.now(INDIA_ZONE);
            DayOfWeek day = now.getDayOfWeek();
            String dayStr = day.name().substring(0, 3); // MON, TUE, etc.

            if (cfg.getBusinessDays() != null && !cfg.getBusinessDays().toUpperCase().contains(dayStr)) {
                return false;
            }

            LocalTime currentTime = now.toLocalTime();
            LocalTime start = LocalTime.parse(cfg.getBusinessHoursStart() != null ? cfg.getBusinessHoursStart() : "09:00");
            LocalTime end = LocalTime.parse(cfg.getBusinessHoursEnd() != null ? cfg.getBusinessHoursEnd() : "19:00");

            return !currentTime.isBefore(start) && !currentTime.isAfter(end);
        } catch (Exception e) {
            return true; // default to open on error
        }
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }

    private AutoMessageConfig createDefaultConfig(Long tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
        AutoMessageConfig cfg = new AutoMessageConfig();
        cfg.setTenant(tenant);
        cfg.setEnabled(true);
        cfg.setIncomingEnabled(true);
        cfg.setOutgoingEnabled(false);
        cfg.setMissedEnabled(true);
        cfg.setPreferredChannel("WHATSAPP");
        return configRepository.save(cfg);
    }
}
