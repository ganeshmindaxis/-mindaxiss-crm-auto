package com.bizauto360.subscription;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;

@RestController
@RequestMapping("/api/v1/billing")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/plans")
    public ResponseEntity<ApiResponse<List<SubscriptionPlan>>> listPlans() {
        return ResponseEntity.ok(ApiResponse.ok(subscriptionService.listPlans()));
    }

    @GetMapping("/subscription")
    public ResponseEntity<ApiResponse<Subscription>> getCurrentSubscription() {
        return ResponseEntity.ok(ApiResponse.ok(subscriptionService.getCurrentSubscription()));
    }

    @PostMapping("/order")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Payment>> createOrder(@RequestBody Map<String, String> req) {
        String planName = req.getOrDefault("planName", "STARTER");
        String cycle = req.getOrDefault("billingCycle", "MONTHLY");

        Payment payment = subscriptionService.createSubscriptionOrder(planName, cycle);
        return ResponseEntity.ok(ApiResponse.ok("Order created", payment));
    }

    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Subscription>> verifyPayment(@RequestBody Map<String, String> req) {
        String orderId = req.get("razorpayOrderId");
        String paymentId = req.get("razorpayPaymentId");
        String planName = req.get("planName");
        String cycle = req.getOrDefault("billingCycle", "MONTHLY");

        Subscription sub = subscriptionService.verifyAndActivateSubscription(orderId, paymentId, planName, cycle);
        return ResponseEntity.ok(ApiResponse.ok("Subscription activated", sub));
    }

    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<List<Payment>>> listPayments() {
        return ResponseEntity.ok(ApiResponse.ok(subscriptionService.listPaymentHistory()));
    }
}
