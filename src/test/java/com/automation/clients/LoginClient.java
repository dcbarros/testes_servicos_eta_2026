package com.automation.clients;

import com.automation.models.response.LoginResponse;
import com.automation.utils.Endpoints;
import com.automation.core.http.RequestFactory;
import com.automation.models.request.LoginRequest;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;

public class LoginClient {
    private final RequestFactory requests;

    public LoginClient(RequestFactory requests) {
        this.requests = requests;
    }

    public LoginResponse login(
            Integer statusCode,
            LoginRequest payload,
            String apiMessage
    ) {

        var response = requests.request()
                .contentType(ContentType.JSON)
                .body(payload)
                .post(Endpoints.LOGIN.getEndpoint())
                .then()
                .log().ifValidationFails()
                .statusCode(statusCode)
                .body("message", equalTo(apiMessage));

        String token = null;

        if (statusCode == HttpStatus.SC_OK) {
            token = response
                    .body("authorization",
                            matchesPattern("^Bearer\\s+\\S+$"))
                    .extract()
                    .path("authorization");
        }

        return new LoginResponse(
                response.extract().path("message"),
                token
        );
    }
}
