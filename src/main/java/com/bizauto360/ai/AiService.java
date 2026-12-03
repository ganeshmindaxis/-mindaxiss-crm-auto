package com.bizauto360.ai;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.bizauto360.automation.AutoMessageConfigRepository;
import com.bizauto360.business.BusinessRepository;
import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;
import com.bizauto360.user.User;
import com.bizauto360.user.UserRepository;
@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);
    private static final int MAX_KNOWLEDGE_CONTEXT_CHARS = 16000;

    @Value("${app.ai.groq.api-key:}")
    private String groqApiKey;

    @Value("${app.ai.groq.model:openai/gpt-oss-120b}")
    private String groqModel;

    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;
    private final KnowledgeDocumentRepository knowledgeRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final AutoMessageConfigRepository autoMessageConfigRepository;
    private final WebsiteCrawlerService websiteCrawlerService;
    private final RestTemplate restTemplate = new RestTemplate();

    public AiService(
            AiConversationRepository conversationRepository,
            AiMessageRepository messageRepository,
            KnowledgeDocumentRepository knowledgeRepository,
            TenantRepository tenantRepository,
            UserRepository userRepository,
            BusinessRepository businessRepository,
            AutoMessageConfigRepository autoMessageConfigRepository,
            WebsiteCrawlerService websiteCrawlerService) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.knowledgeRepository = knowledgeRepository;
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.businessRepository = businessRepository;
        this.autoMessageConfigRepository = autoMessageConfigRepository;
        this.websiteCrawlerService = websiteCrawlerService;
    }

    @Transactional
    public AiMessage chat(Long conversationId, String userPrompt, String userEmail) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        AiConversation conversation;
        if (conversationId != null) {
            conversation = conversationRepository.findByIdAndTenant_Id(conversationId, tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        } else {
            conversation = new AiConversation();
            conversation.setTenant(tenant);
            conversation.setTitle(userPrompt.length() > 50 ? userPrompt.substring(0, 47) + "..." : userPrompt);
            if (userEmail != null) {
                userRepository.findByTenant_IdAndEmail(tenantId, userEmail).ifPresent(conversation::setUser);
            }
            conversation = conversationRepository.save(conversation);
        }

        // Save User Message
        AiMessage userMsg = new AiMessage();
        userMsg.setConversation(conversation);
        userMsg.setRole("USER");
        userMsg.setContent(userPrompt);
        messageRepository.save(userMsg);

        // Retrieve Tenant's Knowledge Base (Tenant Isolation Guarantee)
        List<KnowledgeDocument> docs = knowledgeRepository.findByTenant_Id(tenantId);
        String knowledgeContext = docs.stream()
                .map(d -> "Document: " + d.getTitle() + "\nContent: " + d.getContent())
                .collect(Collectors.joining("\n---\n"));

        // Generate AI Response (Live Groq API or Intelligent Mock)
        String assistantReply;
        int tokens = 50;

        if (groqApiKey != null && !groqApiKey.isBlank()) {
            assistantReply = callGroqApi(userPrompt, knowledgeContext, tenant.getBusinessName());
            tokens = 150;
        } else {
            assistantReply = generateFallbackReply(userPrompt, knowledgeContext, tenant.getBusinessName());
        }

        // Save Assistant Message
        AiMessage assistantMsg = new AiMessage();
        assistantMsg.setConversation(conversation);
        assistantMsg.setRole("ASSISTANT");
        assistantMsg.setContent(assistantReply);
        assistantMsg.setTokensUsed(tokens);

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return messageRepository.save(assistantMsg);
    }

    @Transactional(readOnly = true)
    public List<AiConversation> listConversations() {
        Long tenantId = getRequiredTenantId();
        return conversationRepository.findByTenant_IdOrderByUpdatedAtDesc(tenantId);
    }

    @Transactional(readOnly = true)
    public List<AiMessage> getConversationMessages(Long conversationId) {
        Long tenantId = getRequiredTenantId();
        conversationRepository.findByIdAndTenant_Id(conversationId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        return messageRepository.findByConversation_IdOrderByCreatedAtAsc(conversationId);
    }

    // ================= KNOWLEDGE BASE =================

    @Transactional(readOnly = true)
    public List<KnowledgeDocument> listKnowledgeDocuments() {
        Long tenantId = getRequiredTenantId();
        return knowledgeRepository.findByTenant_Id(tenantId);
    }

    @Transactional
    public KnowledgeDocument addKnowledgeDocument(String title, String content, String sourceType) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setTenant(tenant);
        doc.setTitle(title.trim());
        doc.setContent(content);
        doc.setSourceType(sourceType != null ? sourceType : "TEXT");

        return knowledgeRepository.save(doc);
    }

    @Transactional
    public void deleteKnowledgeDocument(Long docId) {
        Long tenantId = getRequiredTenantId();
        KnowledgeDocument doc = knowledgeRepository.findByIdAndTenant_Id(docId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        knowledgeRepository.delete(doc);
    }

    @Transactional
    public Map<String, Object> syncWebsiteKnowledge(String websiteUrl) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        WebsiteCrawlerService.CrawlResult crawl = websiteCrawlerService.crawlWebsite(websiteUrl);

        // Replace previous WEBSITE-synced knowledge for this tenant so re-syncing stays clean
        List<KnowledgeDocument> existing = knowledgeRepository.findByTenant_IdAndSourceType(tenantId, "WEBSITE");
        if (!existing.isEmpty()) {
            knowledgeRepository.deleteAll(existing);
            knowledgeRepository.flush();
        }

        String title = "Live Website: " + crawl.getNormalizedUrl();
        if (title.length() > 195) {
            title = title.substring(0, 195);
        }

        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setTenant(tenant);
        doc.setTitle(title);
        doc.setContent(crawl.getCombinedContent());
        doc.setSourceType("WEBSITE");
        KnowledgeDocument saved = knowledgeRepository.save(doc);

        // Persist the domain URL on Business profile and AutoMessageConfig so WhatsApp auto-replies send it automatically
        businessRepository.findByTenant_Id(tenantId).ifPresent(b -> {
            b.setWebsite(crawl.getNormalizedUrl());
            businessRepository.save(b);
        });
        autoMessageConfigRepository.findByTenant_Id(tenantId).ifPresent(cfg -> {
            cfg.setWebsiteUrl(crawl.getNormalizedUrl());
            autoMessageConfigRepository.save(cfg);
        });

        Map<String, Object> result = new HashMap<>();
        result.put("document", saved);
        result.put("websiteUrl", crawl.getNormalizedUrl());
        result.put("siteTitle", crawl.getSiteTitle());
        result.put("pagesCrawled", crawl.getCrawledUrls().size());
        result.put("crawledUrls", crawl.getCrawledUrls());
        result.put("characterCount", crawl.getCombinedContent().length());
        return result;
    }

    private String capContext(String context) {
        if (context == null) return "";
        return context.length() > MAX_KNOWLEDGE_CONTEXT_CHARS
                ? context.substring(0, MAX_KNOWLEDGE_CONTEXT_CHARS)
                : context;
    }

    private String callGroqApi(String userPrompt, String knowledgeContext, String businessName) {
        try {
            String url = "https://api.groq.com/openai/v1/chat/completions";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey);

            String capped = capContext(knowledgeContext);
            String systemPrompt = "You are MindAxiss AI Assistant for " + businessName + ".\n"
                    + "Help customers and employees with sales, CRM queries, and business automation.\n"
                    + (capped.isBlank() ? "" : "Relevant Business Knowledge:\n" + capped);

            Map<String, Object> body = new HashMap<>();
            body.put("model", groqModel);
            body.put("messages", List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", userPrompt)
            ));

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            Map<?, ?> response = restTemplate.postForObject(url, requestEntity, Map.class);

            if (response != null && response.containsKey("choices")) {
                List<?> choices = (List<?>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<?, ?> firstChoice = (Map<?, ?>) choices.get(0);
                    Map<?, ?> msg = (Map<?, ?>) firstChoice.get("message");
                    return (String) msg.get("content");
                }
            }
        } catch (Exception ex) {
            log.error("Groq API call error: {}", ex.getMessage());
        }
        return generateFallbackReply(userPrompt, knowledgeContext, businessName);
    }

    /**
     * Public Multi-Tenant Website AI Chat:
     * Answers visitor inquiries using the tenant's knowledge base and business profile.
     */
    @Transactional(readOnly = true)
    public String generateWebsiteChatReply(Tenant tenant, String visitorPrompt, String businessContext) {
        String businessName = tenant.getBusinessName();
        List<KnowledgeDocument> docs = knowledgeRepository.findByTenant_Id(tenant.getId());
        String knowledgeContext = docs.stream()
                .map(d -> d.getTitle() + ":\n" + d.getContent())
                .collect(Collectors.joining("\n\n"));

        String fullContext = capContext((businessContext != null && !businessContext.isBlank() ? businessContext + "\n\n" : "") + knowledgeContext);

        String systemPrompt = "You are the friendly, intelligent, and professional official AI Assistant for \"" + businessName + "\" on their website.\n"
                + "Goal: Answer visitor questions accurately, warmly, and concisely using ONLY the business knowledge provided below.\n"
                + "Rules:\n"
                + "1. Speak on behalf of " + businessName + " using 'we', 'our team', 'our services'.\n"
                + "2. Keep answers concise (2 to 4 sentences) and easy to read.\n"
                + "3. Only answer based on the knowledge provided. Do not invent pricing or services not listed.\n"
                + "4. If the visitor wants a custom quotation, pricing, or consultation, warmly invite them to share their WhatsApp number or connect with us on WhatsApp.\n"
                + (fullContext.isBlank() ? "" : "\n=== Official Business Knowledge & Offerings ===\n" + fullContext);

        try {
            if (groqApiKey != null && !groqApiKey.isBlank()) {
                String reply = callGroqChat(systemPrompt, visitorPrompt);
                if (reply != null && !reply.isBlank()) {
                    return reply;
                }
            }
        } catch (Exception ex) {
            log.error("Error generating website AI chat reply: {}", ex.getMessage());
        }

        return generateFallbackReply(visitorPrompt, fullContext, businessName);
    }

    private String callGroqChat(String systemPrompt, String userPrompt) {
        try {
            String url = "https://api.groq.com/openai/v1/chat/completions";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("model", groqModel != null && !groqModel.isBlank() ? groqModel : "openai/gpt-oss-120b");
            body.put("messages", List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", userPrompt)
            ));
            body.put("max_tokens", 350);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);
            Map<?, ?> response = restTemplate.postForObject(url, requestEntity, Map.class);

            if (response != null && response.containsKey("choices")) {
                List<?> choices = (List<?>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<?, ?> firstChoice = (Map<?, ?>) choices.get(0);
                    Map<?, ?> msg = (Map<?, ?>) firstChoice.get("message");
                    return (String) msg.get("content");
                }
            }
        } catch (Exception ex) {
            log.error("Groq API call error: {}", ex.getMessage());
        }
        return null;
    }

    private String generateFallbackReply(String prompt, String knowledgeContext, String businessName) {
        String lower = prompt != null ? prompt.toLowerCase() : "";
        if (!knowledgeContext.isBlank() && (lower.contains("help") || lower.contains("info") || lower.contains("what") || lower.contains("service") || lower.contains("price"))) {
            String preview = knowledgeContext.length() > 800 ? knowledgeContext.substring(0, 800) + "..." : knowledgeContext;
            return "Based on " + businessName + "'s information:\n" + preview;
        }
        return "Hello! I am the AI Assistant for " + businessName + ". Ask me about our services, pricing, or connect with us on WhatsApp!";
    }

    /**
     * 2-Way WhatsApp AI Auto-Chat:
     * Generates a conversational, human-like sales or customer support reply for an incoming customer WhatsApp text.
     */
    @Transactional(readOnly = true)
    public String generateCustomerWhatsAppReply(Tenant tenant, String customerPhone, String incomingMessage) {
        String businessName = tenant.getBusinessName();
        List<KnowledgeDocument> docs = knowledgeRepository.findByTenant_Id(tenant.getId());
        String knowledgeContext = docs.stream()
                .map(d -> d.getTitle() + ": " + d.getContent())
                .collect(Collectors.joining("\n\n"));

        String cappedKnowledge = capContext(knowledgeContext);
        String systemPrompt = "You are the warm, polite, and professional AI Sales & Customer Support Representative for \"" + businessName + "\".\n"
                + "A customer has messaged you on WhatsApp (" + customerPhone + ").\n"
                + "Goal: Provide a helpful, clear, and welcoming answer in 2 to 4 concise sentences (under 60 words).\n"
                + "Always refer to the business knowledge below when answering product, pricing, service, or policy questions.\n"
                + "If the customer asks something not in the knowledge base, politely assure them that a team member will follow up shortly.\n"
                + (cappedKnowledge.isBlank() ? "" : "\n=== Business Knowledge Base ===\n" + cappedKnowledge);

        try {
            if (groqApiKey != null && !groqApiKey.isBlank()) {
                String reply = callGroqChat(systemPrompt, incomingMessage);
                if (reply != null && !reply.isBlank()) {
                    return reply;
                }
            }
        } catch (Exception ex) {
            log.error("Error generating WhatsApp AI reply: {}", ex.getMessage());
        }

        return "Namaste! Thank you for reaching out to " + businessName + ". We have received your query: \""
                + incomingMessage + "\". Our team has noted this and will assist you right away!";
    }

    /**
     * AI Call Note Summaries & CRM Deal Stage Suggestion:
     * Analyzes phone call events to extract conversation summary, customer sentiment, suggested deal stage, and next action.
     */
    public Map<String, String> analyzeCallEvent(
            String phone,
            String callType,
            int durationSeconds,
            String notes,
            String customerName,
            String businessName) {

        Map<String, String> result = new HashMap<>();
        result.put("summary", "Call with " + customerName + " (" + phone + ") logged as " + callType + " (" + durationSeconds + "s).");
        result.put("sentiment", "NEUTRAL");
        result.put("suggestedStage", durationSeconds > 60 ? "QUALIFIED" : "LEAD");
        result.put("nextAction", "Follow up with customer within 24 hours.");

        String prompt = "Analyze this customer call for " + businessName + ":\n"
                + "- Customer Name: " + customerName + "\n"
                + "- Phone: " + phone + "\n"
                + "- Call Type: " + callType + "\n"
                + "- Duration: " + durationSeconds + " seconds\n"
                + "- Call Notes / Transcription: " + (notes != null && !notes.isBlank() ? notes : "Direct customer voice conversation recorded.") + "\n\n"
                + "Please provide a JSON object with exactly these 4 keys:\n"
                + "{\n"
                + "  \"summary\": \"Concise 2-sentence summary of the discussion and intent\",\n"
                + "  \"sentiment\": \"POSITIVE, NEUTRAL, or CONCERNED\",\n"
                + "  \"suggestedStage\": \"LEAD, QUALIFIED, PROPOSAL, NEGOTIATION, or WON\",\n"
                + "  \"nextAction\": \"Specific actionable next step for the sales executive\"\n"
                + "}";

        try {
            if (groqApiKey != null && !groqApiKey.isBlank()) {
                String raw = callGroqApi(prompt, "", businessName);
                if (raw != null) {
                    int start = raw.indexOf("{");
                    int end = raw.lastIndexOf("}");
                    if (start >= 0 && end > start) {
                        String jsonStr = raw.substring(start, end + 1);
                        String summary = extractJsonField(jsonStr, "summary");
                        String sentiment = extractJsonField(jsonStr, "sentiment");
                        String suggestedStage = extractJsonField(jsonStr, "suggestedStage");
                        String nextAction = extractJsonField(jsonStr, "nextAction");

                        if (summary != null && !summary.isBlank()) result.put("summary", summary);
                        if (sentiment != null && !sentiment.isBlank()) result.put("sentiment", sentiment.toUpperCase());
                        if (suggestedStage != null && !suggestedStage.isBlank()) result.put("suggestedStage", suggestedStage.toUpperCase());
                        if (nextAction != null && !nextAction.isBlank()) result.put("nextAction", nextAction);
                        return result;
                    }
                }
            }
        } catch (Exception ex) {
            log.error("AI call analysis parsing error: {}", ex.getMessage());
        }

        if ("MISSED".equalsIgnoreCase(callType)) {
            result.put("summary", "Missed call from " + customerName + " (" + phone + "). Urgent callback required.");
            result.put("sentiment", "NEUTRAL");
            result.put("suggestedStage", "LEAD");
            result.put("nextAction", "Call customer back immediately and send WhatsApp business card.");
        } else if (durationSeconds > 180) {
            result.put("summary", "In-depth " + (durationSeconds / 60) + "-minute discussion with " + customerName + " demonstrating high buying intent.");
            result.put("sentiment", "POSITIVE");
            result.put("suggestedStage", "PROPOSAL");
            result.put("nextAction", "Draft and send commercial proposal quotation.");
        }

        return result;
    }

    private String extractJsonField(String json, String field) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]*)\"", java.util.regex.Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }
}
