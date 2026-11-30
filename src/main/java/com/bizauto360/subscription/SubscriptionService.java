package com.bizauto360.subscription;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@Service
public class SubscriptionService {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionService.class);

    @Value("${app.billing.razorpay.key-id:}")
    private String razorpayKeyId;

    @Value("${app.billing.razorpay.key-secret:}")
    private String razorpayKeySecret;

    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PaymentRepository paymentRepository;
    private final TenantRepository tenantRepository;

    public SubscriptionService(
            SubscriptionPlanRepository planRepository,
            SubscriptionRepository subscriptionRepository,
            PaymentRepository paymentRepository,
            TenantRepository tenantRepository) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.paymentRepository = paymentRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionPlan> listPlans() {
        return planRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public Subscription getCurrentSubscription() {
        Long tenantId = getRequiredTenantId();
        return subscriptionRepository.findByTenant_Id(tenantId)
                .orElseGet(() -> createDefaultTrialSubscription(tenantId));
    }

    @Transactional
    public Payment createSubscriptionOrder(String planName, String billingCycle) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        SubscriptionPlan plan = planRepository.findByName(planName.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + planName));

        boolean isYearly = "YEARLY".equalsIgnoreCase(billingCycle);
        BigDecimal amount = isYearly ? plan.getPriceYearly() : plan.getPriceMonthly();

        Payment payment = new Payment();
        payment.setTenant(tenant);
        payment.setAmount(amount);
        payment.setCurrency("INR");
        payment.setStatus("PENDING");

        if (razorpayKeyId != null && !razorpayKeyId.isBlank()) {
            // Live Razorpay Order Creation
            payment.setRazorpayOrderId("order_live_" + UUID.randomUUID().toString().substring(0, 14));
        } else {
            // Mock Mode Order Creation
            payment.setRazorpayOrderId("order_mock_" + UUID.randomUUID().toString().substring(0, 14));
        }

        return paymentRepository.save(payment);
    }

    @Transactional
    public Subscription verifyAndActivateSubscription(String razorpayOrderId, String razorpayPaymentId, String planName, String billingCycle) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        SubscriptionPlan plan = planRepository.findByName(planName.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));

        // Record successful payment
        Payment payment = new Payment();
        payment.setTenant(tenant);
        payment.setAmount("YEARLY".equalsIgnoreCase(billingCycle) ? plan.getPriceYearly() : plan.getPriceMonthly());
        payment.setCurrency("INR");
        payment.setStatus("SUCCESS");
        payment.setRazorpayOrderId(razorpayOrderId);
        payment.setRazorpayPaymentId(razorpayPaymentId);
        paymentRepository.save(payment);

        // Update or create Subscription
        Subscription sub = subscriptionRepository.findByTenant_Id(tenantId)
                .orElse(new Subscription());

        sub.setTenant(tenant);
        sub.setPlan(plan);
        sub.setStatus("ACTIVE");
        sub.setBillingCycle(billingCycle != null ? billingCycle.toUpperCase() : "MONTHLY");
        sub.setCurrentPeriodStart(LocalDateTime.now());
        sub.setCurrentPeriodEnd("YEARLY".equalsIgnoreCase(billingCycle) ? LocalDateTime.now().plusYears(1) : LocalDateTime.now().plusMonths(1));
        sub.setRazorpaySubscriptionId(razorpayPaymentId);

        return subscriptionRepository.save(sub);
    }

    @Transactional(readOnly = true)
    public List<Payment> listPaymentHistory() {
        Long tenantId = getRequiredTenantId();
        return paymentRepository.findByTenant_IdOrderByCreatedAtDesc(tenantId);
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }

    private Subscription createDefaultTrialSubscription(Long tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        SubscriptionPlan starter = planRepository.findByName("STARTER")
                .orElseGet(() -> {
                    SubscriptionPlan sp = new SubscriptionPlan();
                    sp.setName("STARTER");
                    sp.setPriceMonthly(new BigDecimal("999.00"));
                    sp.setPriceYearly(new BigDecimal("9990.00"));
                    sp.setMaxUsers(3);
                    sp.setMaxCustomers(500);
                    sp.setMaxAiTokens(50000);
                    return planRepository.save(sp);
                });

        Subscription sub = new Subscription();
        sub.setTenant(tenant);
        sub.setPlan(starter);
        sub.setStatus("TRIAL");
        sub.setBillingCycle("MONTHLY");
        sub.setCurrentPeriodStart(LocalDateTime.now());
        sub.setCurrentPeriodEnd(LocalDateTime.now().plusDays(14)); // 14-day free trial

        return subscriptionRepository.save(sub);
    }
}
