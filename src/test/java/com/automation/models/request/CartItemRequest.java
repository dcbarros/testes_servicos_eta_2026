package com.automation.models.request;

public record CartItemRequest(
        String idProduto,
        Integer quantidade
) {}
