package com.example.GeneralLedger.Tenent;

import com.example.GeneralLedger.Model.Security.UserPrinciple;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver {

    private static final String DEFAULT_SCHEMA = "public";

    @Override
    public String resolveCurrentTenantIdentifier() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // fallback if no user is authenticated (startup, anonymous request, or JWT missing)
        if (authentication == null || !authentication.isAuthenticated()) {
            System.out.println("No authenticated user, using default schema: " + DEFAULT_SCHEMA);
            return DEFAULT_SCHEMA;
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserPrinciple)) {
            System.out.println("Principal not instance of UserPrinciple, using default schema: " + DEFAULT_SCHEMA);
            return DEFAULT_SCHEMA;
        }

        UserPrinciple user = (UserPrinciple) principal;

        // get schema from user, fallback to public
        String schema = user.getShemaName();
        System.out.println("Resolved tenant for user " + user.getUsername() + ": " + (schema == null ? DEFAULT_SCHEMA : schema));
        return schema == null ? DEFAULT_SCHEMA : schema;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
