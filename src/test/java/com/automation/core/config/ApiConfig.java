package com.automation.core.config;

import java.io.IOException;
import java.net.URI;
import java.util.Properties;

public record ApiConfig(
        String baseUrl,
        int connectTimeout,
        int readTimeout
) {
    public ApiConfig {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "BaseURL é um requisito do projeto"
            );
        }

        URI uri = URI.create(baseUrl);

        if (uri.getHost() == null
                || !("http".equalsIgnoreCase(uri.getScheme())
                || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getQuery() != null
                || uri.getFragment() != null
                || uri.getUserInfo() != null) {

            throw new IllegalArgumentException(
                    "API URL inválida"
            );
        }

        if (connectTimeout <= 0 || readTimeout <= 0) {
            throw new IllegalArgumentException(
                    "Timeout devem ser positivos"
            );
        }
    }

    public static ApiConfig load() {
        String environment = System.getProperty(
                "env",
                System.getenv().getOrDefault("API_ENV", "hml")
        );

        Properties properties = new Properties();

        String path = "environments/" + environment + ".properties";

        try (var input = ApiConfig.class
                .getClassLoader()
                .getResourceAsStream(path)) {

            if (input == null) {
                throw new IllegalArgumentException(
                        "Variáveis de ambiente não encontradas: " + environment
                );
            }

            properties.load(input);

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Não é possivél carregar as variáveis", e
            );
        }

        String baseUrl = System.getProperty(
                "api.baseUrl",
                System.getenv().getOrDefault(
                        "API_BASE_URL",
                        properties.getProperty("api.baseUrl")
                )
        );

        return new ApiConfig(
                baseUrl,
                Integer.parseInt(
                        properties.getProperty("api.connectTimeout", "5000")
                ),
                Integer.parseInt(
                        properties.getProperty("api.readTimeout", "10000")
                )
        );
    }
}


