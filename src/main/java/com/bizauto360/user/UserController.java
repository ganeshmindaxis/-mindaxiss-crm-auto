package com.bizauto360.user;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizauto360.common.response.ApiResponse;
import com.bizauto360.user.dto.AcceptInvitationRequest;
import com.bizauto360.user.dto.InviteUserRequest;
import com.bizauto360.user.dto.UpdateUserStatusRequest;
import com.bizauto360.user.dto.UserRegistrationRequest;
import com.bizauto360.user.dto.UserResponse;

import jakarta.validation.Valid;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // List all users belonging to the authenticated tenant
    @GetMapping("/api/v1/users")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> listUsers() {
        List<UserResponse> users = userService.listTenantUsers();
        return ResponseEntity.ok(ApiResponse.ok(users));
    }

    // Get specific user in current tenant (prevents IDOR)
    @GetMapping("/api/v1/users/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable("userId") Long userId) {
        UserResponse user = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.ok(user));
    }

    // Invite new team member
    @PostMapping("/api/v1/users/invite")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> inviteUser(
            @Valid @RequestBody InviteUserRequest request) {

        String token = userService.inviteUser(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created("Invitation created successfully", Map.of("invitationToken", token)));
    }

    // Accept invitation (public endpoint)
    @PostMapping("/api/v1/users/accept-invitation")
    public ResponseEntity<ApiResponse<UserResponse>> acceptInvitation(
            @Valid @RequestBody AcceptInvitationRequest request) {

        UserResponse response = userService.acceptInvitation(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created("Account activated successfully", response));
    }

    // Change user status (Activate/Deactivate/Lock)
    @PatchMapping("/api/v1/users/{userId}/status")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable("userId") Long userId,
            @Valid @RequestBody UpdateUserStatusRequest request) {

        UserResponse updated = userService.updateUserStatus(userId, request.getStatus());
        return ResponseEntity.ok(ApiResponse.ok("User status updated successfully", updated));
    }

    // Legacy owner registration endpoint for backward compatibility
    @PostMapping("/api/v1/tenants/{tenantId}/users/owner")
    public ResponseEntity<ApiResponse<UserResponse>> registerOwnerLegacy(
            @PathVariable("tenantId") Long tenantId,
            @Valid @RequestBody UserRegistrationRequest request) {

        UserResponse response = userService.registerOwner(tenantId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created("Owner registered successfully", response));
    }
}
