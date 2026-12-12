package com.automation.models.request;

public record UserRequest(
        String nome,
        String email,
        String password,
        String administrador
) {}
