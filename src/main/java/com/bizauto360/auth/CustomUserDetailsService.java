
package com.bizauto360.auth;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.bizauto360.user.User;
import com.bizauto360.user.UserRepository;
import com.bizauto360.user.UserStatus;

@Service
public class CustomUserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthenticatedUser loadUserByEmailAndTenantId(
            String email, Long tenantId) {

        User user = userRepository
                .findByTenant_IdAndEmail(tenantId, email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UsernameNotFoundException(
                    "User account is not active");
        }

        return new AuthenticatedUser(
                user.getId(),
                user.getTenant().getId(),
                user.getEmail(),
                user.getPassword(),
                user.getRole().name()
        );
    }
}
