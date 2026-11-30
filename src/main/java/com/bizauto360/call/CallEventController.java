package com.bizauto360.call;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;

@RestController
@RequestMapping("/api/v1/calls")
public class CallEventController {

    private final CallEventService callEventService;

    public CallEventController(CallEventService callEventService) {
        this.callEventService = callEventService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CallEvent>>> listCalls() {
        return ResponseEntity.ok(ApiResponse.ok(callEventService.listCallEvents()));
    }

    @PostMapping("/{id}/ai-summary")
    public ResponseEntity<ApiResponse<CallEvent>> generateAiSummary(@PathVariable("id") Long id) {
        CallEvent event = callEventService.generateAiSummary(id);
        return ResponseEntity.ok(ApiResponse.ok("AI summary generated successfully", event));
    }

    @PostMapping("/log")
    public ResponseEntity<ApiResponse<CallEvent>> logCall(
            @RequestHeader(value = "X-Device-Api-Key", required = false) String apiKey,
            @RequestBody Map<String, Object> req) {

        String phone = (String) req.get("phoneNumber");
        String callerName = (String) req.get("callerName");
        String callType = (String) req.getOrDefault("callType", "INCOMING");
        int duration = req.get("durationSeconds") != null ? ((Number) req.get("durationSeconds")).intValue() : 0;
        String notes = (String) req.get("notes");

        CallEvent event = callEventService.logCallEvent(phone, callerName, callType, duration, LocalDateTime.now(), notes, apiKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created("Call logged", event));
    }
}
