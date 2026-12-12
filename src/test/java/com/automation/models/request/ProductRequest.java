package com.automation.models.request;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ProductRequest(
        String nome,
        Integer preco,
        String descricao,
        Integer quantidade
) {}
