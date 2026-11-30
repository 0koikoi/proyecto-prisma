package com.prisma.api.infrastructure.config;

import com.prisma.api.application.port.CurrentUserProvider;
import com.prisma.api.domain.entities.User;
import com.prisma.api.domain.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Proveedor de usuario autenticado conectado al SecurityContext de Spring Security.
 */
@Component
@Primary
public class SpringSecurityCurrentUserProvider implements CurrentUserProvider {

    private final UserRepository userRepository;

    public SpringSecurityCurrentUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Se requiere una sesión autenticada.");
        }

        return userRepository.findByUsernameIgnoreCase(jwtAuthentication.getName())
                .filter(User::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida."));
    }

    @Override
    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }
}
