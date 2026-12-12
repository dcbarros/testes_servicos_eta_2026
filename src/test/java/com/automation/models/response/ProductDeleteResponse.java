package com.automation.models.response;

import java.util.List;

public record ProductDeleteResponse(
        String message,
        List<String> cartId
) {
}
