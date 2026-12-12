package com.automation.models.request;

import java.util.List;

public record CartRequest(
        List<CartItemRequest> produtos
) {}
