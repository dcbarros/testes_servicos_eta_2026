package com.automation.models.response;

public record UserResponse(
        String id,
        String nome,
        String email,
        String password,
        String administrador,
        String token
) {
}
