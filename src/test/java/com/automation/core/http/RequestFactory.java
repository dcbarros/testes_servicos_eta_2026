package com.automation.core.http;

import com.automation.core.auth.AuthStrategy;
import com.automation.core.config.ApiConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;

import static io.restassured.RestAssured.given;
import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static io.restassured.config.LogConfig.logConfig;
import static io.restassured.config.RedirectConfig.redirectConfig;

public final class RequestFactory {

    private final ApiConfig config;
    private final AuthStrategy auth;
    private final RestAssuredConfig restConfig;

    public RequestFactory(ApiConfig config, AuthStrategy auth) {
        this.config = Objects.requireNonNull(config);
        this.auth = Objects.requireNonNull(auth);
        this.restConfig = buildConfig();
    }

    public RequestFactory(ApiConfig config) {
        this(config, AuthStrategy.none());
    }

    public RequestSpecification request() {

        RequestSpecification request = given()
                .baseUri(config.baseUrl())
                .config(restConfig);

        auth.apply(request);

        return request;
    }

    private RestAssuredConfig buildConfig() {

        return RestAssuredConfig.config()
                .httpClient(
                        httpClientConfig()
                                .connectTimeout(
                                        Duration.ofMillis(config.connectTimeout())
                                )
                                .readTimeout(
                                        Duration.ofMillis(config.readTimeout())
                                )
                )
                .logConfig(
                        logConfig()
                                .blacklistHeader("Authorization")
                );
    }
}
