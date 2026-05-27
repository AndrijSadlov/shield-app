package ua.viit.shield.dto.auth;

public record LoginResponse(
        String token,
        Long userId,
        String username,
        String fullName
) {}
