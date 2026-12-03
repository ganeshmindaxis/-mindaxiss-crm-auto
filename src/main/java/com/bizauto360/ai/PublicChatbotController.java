package com.bizauto360.ai;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.automation.AutoMessageConfig;
import com.bizauto360.automation.AutoMessageConfigRepository;
import com.bizauto360.business.Business;
import com.bizauto360.business.BusinessRepository;
import com.bizauto360.common.response.ApiResponse;
import com.bizauto360.crm.Customer;
import com.bizauto360.crm.CustomerRepository;
import com.bizauto360.crm.Task;
import com.bizauto360.crm.TaskRepository;
import com.bizauto360.messaging.whatsapp.WhatsAppService;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;

@RestController
@RequestMapping
public class PublicChatbotController {

    private static final Logger log = LoggerFactory.getLogger(PublicChatbotController.class);
    private static final Pattern PHONE_REGEX = Pattern.compile("(?:\\+?91[\\-\\s]?)?[6-9]\\d{9}");

    private final TenantRepository tenantRepository;
    private final BusinessRepository businessRepository;
    private final AutoMessageConfigRepository autoMessageConfigRepository;
    private final CustomerRepository customerRepository;
    private final TaskRepository taskRepository;
    private final AiService aiService;
    private final WhatsAppService whatsAppService;

    public PublicChatbotController(
            TenantRepository tenantRepository,
            BusinessRepository businessRepository,
            AutoMessageConfigRepository autoMessageConfigRepository,
            CustomerRepository customerRepository,
            TaskRepository taskRepository,
            AiService aiService,
            WhatsAppService whatsAppService) {
        this.tenantRepository = tenantRepository;
        this.businessRepository = businessRepository;
        this.autoMessageConfigRepository = autoMessageConfigRepository;
        this.customerRepository = customerRepository;
        this.taskRepository = taskRepository;
        this.aiService = aiService;
        this.whatsAppService = whatsAppService;
    }

    /**
     * Get initial config for the website chatbot widget.
     * E.g. GET /api/v1/public/chat/config?tenant=s-it
     */
    @GetMapping("/api/v1/public/chat/config")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getChatConfig(
            @RequestParam(value = "tenant", required = false) String tenantParam) {

        Tenant tenant = resolveTenant(tenantParam);
        if (tenant == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Tenant not found"));
        }

        Optional<Business> bizOpt = businessRepository.findByTenant_Id(tenant.getId());
        Optional<AutoMessageConfig> cfgOpt = autoMessageConfigRepository.findByTenant_Id(tenant.getId());

        String businessName = tenant.getBusinessName();
        String phone = tenant.getPhone();
        String website = "";
        String hours = "09:00 - 19:00";
        String catalogUrl = "https://mindaxiss-crm-auto.onrender.com/c/" + tenant.getSlug();

        if (bizOpt.isPresent()) {
            Business b = bizOpt.get();
            if (b.getWebsite() != null && !b.getWebsite().isBlank()) {
                website = b.getWebsite();
                catalogUrl = website;
            }
        }
        if (cfgOpt.isPresent()) {
            AutoMessageConfig cfg = cfgOpt.get();
            hours = cfg.getBusinessHoursStart() + " - " + cfg.getBusinessHoursEnd();
            if (cfg.getWebsiteUrl() != null && !cfg.getWebsiteUrl().isBlank() && !cfg.getWebsiteUrl().contains("mycompany.com")) {
                catalogUrl = cfg.getWebsiteUrl();
            } else if (cfg.getCatalogPdfUrl() != null && !cfg.getCatalogPdfUrl().isBlank()) {
                catalogUrl = cfg.getCatalogPdfUrl();
            }
        }

        String cleanPhone = phone != null ? phone.replaceAll("[^0-9]", "") : "";
        String whatsAppUrl = !cleanPhone.isEmpty() 
                ? "https://wa.me/" + cleanPhone + "?text=Hi%20" + businessName.replace(" ", "%20") + "%2C%20I%20have%20an%20inquiry" 
                : "";

        Map<String, Object> data = new HashMap<>();
        data.put("businessName", businessName);
        data.put("slug", tenant.getSlug());
        data.put("phone", phone);
        data.put("website", website);
        data.put("hours", hours);
        data.put("catalogUrl", catalogUrl);
        data.put("whatsAppUrl", whatsAppUrl);
        data.put("greeting", "Hello! Welcome to " + businessName + ". How can we assist you with our services today?");
        data.put("quickPrompts", List.of(
                "What services do you offer?",
                "How much does it cost?",
                "Can you share your catalog?",
                "Connect on WhatsApp"
        ));

        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    /**
     * Process an incoming message from a website visitor using Groq AI.
     * E.g. POST /api/v1/public/chat
     */
    @PostMapping("/api/v1/public/chat")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> chat(
            @RequestBody Map<String, Object> req) {

        String tenantParam = (String) req.getOrDefault("tenant", "s-it");
        String message = (String) req.get("message");
        String visitorName = (String) req.get("visitorName");
        String visitorPhone = (String) req.get("visitorPhone");

        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Message cannot be empty"));
        }

        Tenant tenant = resolveTenant(tenantParam);
        if (tenant == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Tenant not found"));
        }

        // Automatic Lead Capture: Check if user shared phone number in chat or payload
        String detectedPhone = extractPhone(message);
        if (detectedPhone == null && visitorPhone != null) {
            detectedPhone = extractPhone(visitorPhone);
        }

        boolean leadCaptured = false;
        if (detectedPhone != null && !detectedPhone.isBlank()) {
            leadCaptured = true;
            captureLead(tenant, detectedPhone, visitorName, message);
        }

        // Build business context summary
        StringBuilder sb = new StringBuilder();
        sb.append("Business Name: ").append(tenant.getBusinessName()).append("\n");
        sb.append("Contact Phone / WhatsApp: ").append(tenant.getPhone()).append("\n");
        sb.append("Email: ").append(tenant.getEmail()).append("\n");
        sb.append("Website / Profile: ").append(
                businessRepository.findByTenant_Id(tenant.getId())
                        .map(Business::getWebsite)
                        .filter(w -> w != null && !w.isBlank())
                        .orElse("https://mindaxiss-crm-auto.onrender.com/c/" + tenant.getSlug())
        ).append("\n");

        businessRepository.findByTenant_Id(tenant.getId()).ifPresent(b -> {
            if (b.getIndustry() != null) sb.append("Industry: ").append(b.getIndustry()).append("\n");
            if (b.getWebsite() != null) sb.append("Website: ").append(b.getWebsite()).append("\n");
            if (b.getAddressLine1() != null) sb.append("Address: ").append(b.getAddressLine1()).append(", ").append(b.getCity()).append("\n");
        });

        autoMessageConfigRepository.findByTenant_Id(tenant.getId()).ifPresent(c -> {
            sb.append("Working Hours: ").append(c.getBusinessHoursStart()).append(" - ").append(c.getBusinessHoursEnd()).append("\n");
            sb.append("Working Days: ").append(c.getBusinessDays()).append("\n");
        });

        // Generate Domain AI reply using Groq
        String reply = aiService.generateWebsiteChatReply(tenant, message, sb.toString());

        // Append lead confirmation if phone was just captured
        if (leadCaptured) {
            reply = reply + "\n\n✓ Thank you! We have noted your contact number (" + detectedPhone + "). Our team will follow up on WhatsApp shortly!";
        }

        String cleanPhone = tenant.getPhone() != null ? tenant.getPhone().replaceAll("[^0-9]", "") : "";
        String whatsAppUrl = !cleanPhone.isEmpty() 
                ? "https://wa.me/" + cleanPhone + "?text=Hi%20" + tenant.getBusinessName().replace(" ", "%20")
                : "";

        Map<String, Object> res = new HashMap<>();
        res.put("reply", reply);
        res.put("businessName", tenant.getBusinessName());
        res.put("leadCaptured", leadCaptured);
        res.put("whatsAppUrl", whatsAppUrl);

        return ResponseEntity.ok(ApiResponse.ok(res));
    }

    /**
     * Explicit lead submission form from the website widget.
     * E.g. POST /api/v1/public/chat/lead
     */
    @PostMapping("/api/v1/public/chat/lead")
    @Transactional
    public ResponseEntity<ApiResponse<Map<String, Object>>> submitLead(
            @RequestBody Map<String, String> req) {

        String tenantParam = req.getOrDefault("tenant", "s-it");
        String name = req.get("name");
        String phone = req.get("phone");
        String note = req.get("note");

        Tenant tenant = resolveTenant(tenantParam);
        if (tenant == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Tenant not found"));
        }

        String clean = extractPhone(phone);
        if (clean == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid phone number"));
        }

        captureLead(tenant, clean, name, note != null ? note : "Submitted via website chat widget");

        return ResponseEntity.ok(ApiResponse.ok("Lead captured successfully", Map.of(
                "status", "SUCCESS",
                "phone", clean,
                "businessName", tenant.getBusinessName()
        )));
    }

    /**
     * Serves the embeddable chatbot.js script.
     * E.g. GET /chatbot.js or GET /api/v1/public/chatbot.js
     */
    @GetMapping(value = {"/chatbot.js", "/api/v1/public/chatbot.js"}, produces = "application/javascript")
    public ResponseEntity<String> serveChatbotJs() {
        File file = new File("src/main/resources/static/chatbot.js");
        if (file.exists()) {
            try {
                String js = Files.readString(file.toPath());
                return ResponseEntity.ok()
                        .header("Cache-Control", "no-cache, no-store, must-revalidate")
                        .body(js);
            } catch (IOException ignored) {}
        }

        // Fallback reading from classpath
        try {
            ClassPathResource res = new ClassPathResource("static/chatbot.js");
            if (res.exists()) {
                String js = new String(res.getInputStream().readAllBytes());
                return ResponseEntity.ok().body(js);
            }
        } catch (Exception ignored) {}

        return ResponseEntity.notFound().build();
    }

    private Tenant resolveTenant(String param) {
        if (param == null || param.isBlank()) {
            param = "s-it";
        }
        Optional<Tenant> opt = tenantRepository.findBySlug(param);
        if (opt.isPresent()) return opt.get();

        try {
            Long id = Long.parseLong(param);
            return tenantRepository.findById(id).orElse(null);
        } catch (NumberFormatException e) {
            return tenantRepository.findBySlug("s-it").orElse(null);
        }
    }

    private String extractPhone(String text) {
        if (text == null) return null;
        Matcher m = PHONE_REGEX.matcher(text);
        if (m.find()) {
            return m.group().replaceAll("[^0-9+]", "");
        }
        return null;
    }

    private void captureLead(Tenant tenant, String phone, String name, String message) {
        try {
            Customer customer = customerRepository.findByTenant_IdAndPhone(tenant.getId(), phone).orElse(null);
            if (customer == null) {
                customer = new Customer();
                customer.setTenant(tenant);
                customer.setName(name != null && !name.isBlank() ? name : "Website Lead " + phone);
                customer.setPhone(phone);
                customer.setSource("WEBSITE_AI_CHAT");
                customer.setStatus("ACTIVE");
                customerRepository.save(customer);
            }

            Task task = new Task();
            task.setTenant(tenant);
            task.setTitle("Website AI Chat Lead from " + phone);
            task.setDescription("Visitor asked on website: " + (message != null ? message : "New inquiry"));
            task.setPriority("HIGH");
            task.setStatus("PENDING");
            task.setDueDate(LocalDateTime.now().plusHours(1));
            taskRepository.save(task);

            // Trigger automated WhatsApp catalog greeting if possible
            try {
                String cardLink = "https://bizauto360.com/c/" + tenant.getSlug();
                String autoReply = "Namaste! Thank you for connecting with " + tenant.getBusinessName() 
                        + " on our website. Explore our portfolio, digital card, and catalog here: " + cardLink;
                whatsAppService.sendAutoMessage(tenant, phone, autoReply);
            } catch (Exception ex) {
                log.warn("Could not dispatch after-chat WhatsApp message: {}", ex.getMessage());
            }

            log.info("✓ Captured website lead from {} for tenant {}", phone, tenant.getSlug());
        } catch (Exception ex) {
            log.error("Failed to capture website lead: {}", ex.getMessage());
        }
    }
}
