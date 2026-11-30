package com.bizauto360.call;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.ai.AiService;
import com.bizauto360.automation.AutoMessageService;
import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.crm.Customer;
import com.bizauto360.crm.CustomerRepository;
import com.bizauto360.crm.Task;
import com.bizauto360.crm.TaskRepository;
import com.bizauto360.device.Device;
import com.bizauto360.device.DeviceRepository;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@Service
public class CallEventService {

    private final CallEventRepository callEventRepository;
    private final CustomerRepository customerRepository;
    private final DeviceRepository deviceRepository;
    private final TenantRepository tenantRepository;
    private final TaskRepository taskRepository;
    private final AutoMessageService autoMessageService;
    private final AiService aiService;

    public CallEventService(
            CallEventRepository callEventRepository,
            CustomerRepository customerRepository,
            DeviceRepository deviceRepository,
            TenantRepository tenantRepository,
            TaskRepository taskRepository,
            AutoMessageService autoMessageService,
            AiService aiService) {
        this.callEventRepository = callEventRepository;
        this.customerRepository = customerRepository;
        this.deviceRepository = deviceRepository;
        this.tenantRepository = tenantRepository;
        this.taskRepository = taskRepository;
        this.autoMessageService = autoMessageService;
        this.aiService = aiService;
    }

    @Transactional(readOnly = true)
    public List<CallEvent> listCallEvents() {
        Long tenantId = getRequiredTenantId();
        return callEventRepository.findByTenant_IdOrderByCallTimestampDesc(tenantId);
    }

    @Transactional
    public CallEvent logCallEvent(String phone, String callType, int durationSeconds, LocalDateTime timestamp, String notes, String apiKey) {
        return logCallEvent(phone, null, callType, durationSeconds, timestamp, notes, apiKey);
    }

    @Transactional
    public CallEvent logCallEvent(String phone, String callerName, String callType, int durationSeconds, LocalDateTime timestamp, String notes, String apiKey) {
        Long tenantId = TenantContext.getTenantId();
        Device device = null;

        // If called by Android companion via device API key:
        if (apiKey != null && !apiKey.isBlank()) {
            device = deviceRepository.findByApiKeyAndStatus(apiKey, "ACTIVE")
                    .orElseThrow(() -> new UnauthorizedException("Invalid device API key"));
            tenantId = device.getTenant().getId();
            device.setLastSyncAt(LocalDateTime.now());
            deviceRepository.save(device);
        }

        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        CallEvent event = new CallEvent();
        event.setTenant(tenant);
        event.setDevice(device);
        if (device != null && device.getAssignedUser() != null) {
            event.setUser(device.getAssignedUser());
        }
        event.setPhoneNumber(phone);
        event.setCallType(callType != null ? callType.toUpperCase() : "INCOMING");
        event.setDurationSeconds(durationSeconds);
        event.setCallTimestamp(timestamp != null ? timestamp : LocalDateTime.now());
        event.setNotes(notes);

        // Auto-match or create Customer in CRM
        Customer customer = customerRepository.findByTenant_IdAndPhone(tenantId, phone).orElse(null);
        if (customer == null) {
            customer = new Customer();
            customer.setTenant(tenant);
            customer.setName(callerName != null && !callerName.isBlank() && !callerName.equalsIgnoreCase("Unknown") 
                    ? callerName : "Caller " + phone);
            customer.setPhone(phone);
            customer.setCustomerType("INDIVIDUAL");
            customer.setSource("ANDROID_COMPANION");
            customer.setStatus("ACTIVE");
            customer = customerRepository.save(customer);
        }
        if (customer != null) {
            event.setCustomer(customer);
        }

        // Intelligent Automation: If missed call, automatically schedule follow-up task
        if ("MISSED".equalsIgnoreCase(callType)) {
            Task followUp = new Task();
            followUp.setTenant(tenant);
            followUp.setTitle("Follow up missed call from " + phone);
            followUp.setDescription("Auto-created from missed call event at " + event.getCallTimestamp());
            followUp.setPriority("HIGH");
            followUp.setStatus("PENDING");
            followUp.setDueDate(LocalDateTime.now().plusHours(2));
            followUp.setRelatedType("CALL_EVENT");
            if (device != null && device.getAssignedUser() != null) {
                followUp.setAssignedUser(device.getAssignedUser());
            }
            taskRepository.save(followUp);
            event.setFollowupCreated(true);
        }

        CallEvent savedEvent = callEventRepository.saveAndFlush(event);

        // Intelligent CONNECTit-style After-Call Auto-Messaging Trigger
        try {
            autoMessageService.processAfterCallEvent(savedEvent);
        } catch (Exception ex) {
            // Non-blocking log
        }

        // Resolve SIM SMS text for Android Companion Option 1 (Zero Cost SIM SMS)
        try {
            String smsText = autoMessageService.resolveAutoReplyText(savedEvent);
            if (smsText != null && !smsText.isBlank()) {
                savedEvent.setAutoReplySms(smsText);
                savedEvent.setSendSimSms(true);
            }
        } catch (Exception ex) {
            // Non-blocking log
        }

        return savedEvent;
    }

    @Transactional
    public CallEvent generateAiSummary(Long callId) {
        Long tenantId = getRequiredTenantId();
        CallEvent event = callEventRepository.findById(callId)
                .orElseThrow(() -> new ResourceNotFoundException("Call event not found"));

        if (!event.getTenant().getId().equals(tenantId)) {
            throw new UnauthorizedException("Access denied to this call event");
        }

        String customerName = event.getCustomer() != null ? event.getCustomer().getName() : "Unsaved Contact";
        String businessName = event.getTenant().getBusinessName();

        Map<String, String> analysis = aiService.analyzeCallEvent(
                event.getPhoneNumber(),
                event.getCallType(),
                event.getDurationSeconds(),
                event.getNotes(),
                customerName,
                businessName
        );

        event.setAiSummary(analysis.get("summary"));
        event.setAiSentiment(analysis.get("sentiment"));
        event.setSuggestedStage(analysis.get("suggestedStage"));
        event.setAiNextAction(analysis.get("nextAction"));

        return callEventRepository.save(event);
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }
}
