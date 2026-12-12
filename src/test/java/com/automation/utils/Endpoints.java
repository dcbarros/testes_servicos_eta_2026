package com.automation.utils;

public enum Endpoints {

    USUARIOS("/usuarios"),
    PRODUTOS("/produtos"),
    LOGIN("/login"),
    CARRINHOS("/carrinhos"),
    CONCLUIR_COMPRA("/carrinhos/concluir-compra"),
    CANCELAR_COMPRA("/carrinhos/cancelar-compra");

    private final String endpoint;

    Endpoints(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String withId() {
        return endpoint + "/{id}";
    }
}
