package com.hungjava.auth.security.current.impl;

import com.hungjava.auth.security.current.CurrentUser;
import com.hungjava.user.domain.entity.UserEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityContextCurrentUser implements CurrentUser {

    @Override
    public Long getUserId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("User not authenticated");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UserEntity user) {
            return user.getId();
        }

        throw new IllegalStateException(
                "Principal is not User entity, actual type: "
                        + principal.getClass().getName()
        );
    }
}
