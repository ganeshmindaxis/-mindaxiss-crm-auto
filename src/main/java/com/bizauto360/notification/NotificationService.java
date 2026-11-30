package com.bizauto360.notification;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;
import com.bizauto360.user.User;
import com.bizauto360.user.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            TenantRepository tenantRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Notification> listNotifications() {
        Long tenantId = getRequiredTenantId();
        return notificationRepository.findByTenant_IdOrderByCreatedAtDesc(tenantId);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount() {
        Long tenantId = getRequiredTenantId();
        return notificationRepository.countByTenant_IdAndReadStatusFalse(tenantId);
    }

    @Transactional
    public Notification createNotification(String title, String message, String type, Long userId) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        Notification n = new Notification();
        n.setTenant(tenant);
        n.setTitle(title);
        n.setMessage(message);
        n.setType(type != null ? type : "INFO");
        if (userId != null) {
            userRepository.findByIdAndTenant_Id(userId, tenantId).ifPresent(n::setUser);
        }
        return notificationRepository.save(n);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        Long tenantId = getRequiredTenantId();
        Notification n = notificationRepository.findById(notificationId)
                .filter(item -> item.getTenant().getId().equals(tenantId))
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        n.setReadStatus(true);
        notificationRepository.save(n);
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }
}
