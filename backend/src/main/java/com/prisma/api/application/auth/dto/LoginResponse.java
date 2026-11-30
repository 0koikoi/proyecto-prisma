package com.prisma.api.application.auth.dto;

public record LoginResponse(
        String token,
        User user,
        long expiresIn
) {
    public static LoginResponse from(com.prisma.api.application.auth.AuthService.AuthResponse response) {
        var user = response.user();
        return new LoginResponse(
                response.token(),
                new User(user.id(), user.username(), user.fullName(), user.role(), user.mustChangePassword()),
                response.expiresIn());
    }

    public record User(Long id, String username, String fullName, String role, boolean mustChangePassword) {
    }
}
