package com.bizauto360.user;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.DuplicateResourceException;
import com.bizauto360.common.exception.ForbiddenException;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;
import com.bizauto360.user.dto.AcceptInvitationRequest;
import com.bizauto360.user.dto.InviteUserRequest;
import com.bizauto360.user.dto.UserRegistrationRequest;
import com.bizauto360.user.dto.UserResponse;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final UserInvitationRepository invitationRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            TenantRepository tenantRepository,
            UserInvitationRepository invitationRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.invitationRepository = invitationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse registerOwner(Long tenantId, UserRegistrationRequest request) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByTenant_IdAndEmail(tenantId, email)) {
            throw new DuplicateResourceException("Email is already registered for this business");
        }

        User user = new User();
        user.setTenant(tenant);
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName() == null ? null : request.getLastName().trim());
        user.setEmail(email);
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.OWNER);
        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    @Transactional
    public String inviteUser(InviteUserRequest request) {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByTenant_IdAndEmail(tenantId, email)) {
            throw new DuplicateResourceException("User already exists in this organization with email: " + email);
        }

        if (invitationRepository.existsByTenant_IdAndEmailAndAcceptedFalse(tenantId, email)) {
            throw new DuplicateResourceException("An active invitation already exists for this email");
        }

        String token = UUID.randomUUID().toString();

        UserInvitation invitation = new UserInvitation();
        invitation.setTenant(tenant);
        invitation.setEmail(email);
        invitation.setRole(request.getRole());
        invitation.setToken(token);
        invitation.setExpiresAt(LocalDateTime.now().plusDays(3));
        invitation.setAccepted(false);

        invitationRepository.save(invitation);

        return token;
    }

    @Transactional
    public UserResponse acceptInvitation(AcceptInvitationRequest request) {
        UserInvitation invitation = invitationRepository.findByTokenAndAcceptedFalse(request.getToken().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or expired invitation token"));

        if (invitation.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invitation token has expired");
        }

        Tenant tenant = invitation.getTenant();
        String email = invitation.getEmail();

        if (userRepository.existsByTenant_IdAndEmail(tenant.getId(), email)) {
            throw new DuplicateResourceException("User already registered");
        }

        User user = new User();
        user.setTenant(tenant);
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName() != null ? request.getLastName().trim() : null);
        user.setEmail(email);
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(invitation.getRole());
        user.setStatus(UserStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        invitation.setAccepted(true);
        invitationRepository.save(invitation);

        return mapToResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listTenantUsers() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }

        return userRepository.findByTenant_Id(tenantId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }

        User user = userRepository.findByIdAndTenant_Id(userId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found or does not belong to your tenant"));

        return mapToResponse(user);
    }

    @Transactional
    public UserResponse updateUserStatus(Long userId, UserStatus newStatus) {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }

        User user = userRepository.findByIdAndTenant_Id(userId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() == UserRole.OWNER && newStatus != UserStatus.ACTIVE) {
            throw new ForbiddenException("Cannot deactivate or lock the business owner account");
        }

        user.setStatus(newStatus);
        User updated = userRepository.save(user);
        return mapToResponse(updated);
    }

    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setTenantId(user.getTenant().getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}
