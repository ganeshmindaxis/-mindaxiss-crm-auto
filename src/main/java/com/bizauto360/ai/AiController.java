package com.bizauto360.ai;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<AiMessage>> chat(
            Authentication authentication,
            @RequestBody Map<String, Object> req) {

        String prompt = (String) (req.get("prompt") != null ? req.get("prompt") : req.get("message"));
        Long convId = req.get("conversationId") != null ? ((Number) req.get("conversationId")).longValue() : null;

        AiMessage response = aiService.chat(convId, prompt, authentication != null ? authentication.getName() : null);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/conversations")
    public ResponseEntity<ApiResponse<List<AiConversation>>> listConversations() {
        return ResponseEntity.ok(ApiResponse.ok(aiService.listConversations()));
    }

    @GetMapping("/conversations/{convId}/messages")
    public ResponseEntity<ApiResponse<List<AiMessage>>> getMessages(@PathVariable("convId") Long convId) {
        return ResponseEntity.ok(ApiResponse.ok(aiService.getConversationMessages(convId)));
    }

    @GetMapping("/knowledge")
    public ResponseEntity<ApiResponse<List<KnowledgeDocument>>> listKnowledge() {
        return ResponseEntity.ok(ApiResponse.ok(aiService.listKnowledgeDocuments()));
    }

    @PostMapping("/knowledge")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<KnowledgeDocument>> addKnowledge(@RequestBody Map<String, String> req) {
        String title = req.get("title");
        String content = req.get("content");
        String sourceType = req.getOrDefault("sourceType", "TEXT");

        KnowledgeDocument doc = aiService.addKnowledgeDocument(title, content, sourceType);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Document added to knowledge base", doc));
    }

    @PostMapping("/knowledge/sync-website")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> syncWebsiteKnowledge(@RequestBody Map<String, String> req) {
        String websiteUrl = req.get("websiteUrl");
        Map<String, Object> result = aiService.syncWebsiteKnowledge(websiteUrl);
        return ResponseEntity.ok(ApiResponse.ok("Website crawled and indexed into AI knowledge base", result));
    }

    @DeleteMapping("/knowledge/{docId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteKnowledge(@PathVariable("docId") Long docId) {
        aiService.deleteKnowledgeDocument(docId);
        return ResponseEntity.ok(ApiResponse.ok("Document deleted", null));
    }
}
