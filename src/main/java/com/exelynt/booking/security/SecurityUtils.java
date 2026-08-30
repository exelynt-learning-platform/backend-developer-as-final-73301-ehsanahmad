package com.exelynt.booking.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * Returns the current authenticated user's principal.
     * Identity must ALWAYS be read from here (i.e. from the validated JWT),
     * never trusted from a client-supplied request body field like "userId".
     */
    public static UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new IllegalStateException("No authenticated user found in security context");
        }
        return principal;
    }

    public static boolean isAdmin() {
        return getCurrentUser().getRole().equals("ADMIN");
    }
}
