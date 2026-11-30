package com.bizauto360.webhook;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@Service
public class WebhookService {

    private final WebhookRepository webhookRepository;
    private final TenantRepository tenantRepository;

    public WebhookService(
            WebhookRepository webhookRepository,
            TenantRepository tenantRepository) {
        this.webhookRepository = webhookRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public List<Webhook> listWebhooks() {
        Long tenantId = getRequiredTenantId();
        return webhookRepository.findByTenant_Id(tenantId);
    }

    @Transactional
    public Webhook registerWebhook(String endpointUrl, String subscribedEvents) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        Webhook wh = new Webhook();
        wh.setTenant(tenant);
        wh.setEndpointUrl(endpointUrl.trim());
        wh.setSubscribedEvents(subscribedEvents != null ? subscribedEvents : "all");
        wh.setSecretKey("whsec_" + UUID.randomUUID().toString().replace("-", ""));
        wh.setActive(true);

        return webhookRepository.save(wh);
    }

    @Transactional
    public void deleteWebhook(Long webhookId) {
        Long tenantId = getRequiredTenantId();
        Webhook wh = webhookRepository.findByIdAndTenant_Id(webhookId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Webhook not found"));
        webhookRepository.delete(wh);
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }
}
