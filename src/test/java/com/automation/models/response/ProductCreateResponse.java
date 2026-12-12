package com.automation.models.response;

public record ProductCreateResponse(
        String id,
        String nome,
        Integer preco,
        String descricao,
        Integer quantidade
) {
}
