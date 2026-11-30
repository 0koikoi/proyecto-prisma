package com.prisma.api.infrastructure.web;

import com.prisma.api.application.auth.AuthService;
import com.prisma.api.application.auth.dto.LoginRequest;
import com.prisma.api.application.auth.dto.LoginResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return LoginResponse.from(authService.login(request.username(), request.password()));
    }

    @GetMapping("/me")
    public AuthService.UserResponse currentUser(@AuthenticationPrincipal Jwt jwt) {
        return authService.getCurrentUser(jwt.getSubject());
    }

    @PostMapping("/change-password")
    public LoginResponse changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChangePasswordRequest request) {
        return LoginResponse.from(
                authService.changePassword(jwt.getSubject(), request.currentPassword(), request.newPassword()));
    }

    public record ChangePasswordRequest(
            @NotBlank(message = "La contraseña actual es obligatoria")
            @Size(max = 100, message = "La contraseña actual no puede superar 100 caracteres")
            String currentPassword,
            @NotBlank(message = "La nueva contraseña es obligatoria")
            @Size(min = 8, max = 100, message = "La nueva contraseña debe tener entre 8 y 100 caracteres")
            @Pattern(
                    regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[\\W_]).+$",
                    message = "La contraseña debe tener una mayúscula, un número y un símbolo.")
            String newPassword) {
    }
}
