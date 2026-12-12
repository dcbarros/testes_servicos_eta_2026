package com.automation.models.request;

public record LoginRequest(
        String email,
        String password
) {}
