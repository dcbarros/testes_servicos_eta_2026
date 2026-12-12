package com.automation.clients;

import com.automation.utils.ApiMessage;
import com.automation.utils.Endpoints;
import com.automation.core.http.RequestFactory;
import com.automation.models.request.UserRequest;
import com.automation.models.response.UserResponse;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.Assertions;

import static org.hamcrest.Matchers.*;

public class UserClient {

    private static final String ENDPOINT = "/usuarios";
    private final RequestFactory requests;

    public UserClient(RequestFactory requests) {
        this.requests = requests;
    }

    public UserResponse create(
            UserRequest payload,
            Integer statusCode,
            String apiMessage
    ) {

        var response = requests.request()
                .contentType(ContentType.JSON)
                .body(payload)
                .post(Endpoints.USUARIOS.getEndpoint())
                .then()
                .log().ifValidationFails()
                .statusCode(statusCode)
                .body("message", equalTo(apiMessage));

        String userId = null;

        if (statusCode == HttpStatus.SC_CREATED) {

            userId = response
                    .body("_id", not(blankOrNullString()))
                    .extract()
                    .path("_id");

        }

        return new UserResponse(
                userId,
                payload.nome(),
                payload.email(),
                payload.password(),
                payload.administrador(),
                null
        );
    }

    public void delete(
            String userId,
            String cartId,
            Integer statusCode,
            String apiMessage
    ) {

        var response = requests.request()
                .pathParam("id", userId)
                .delete(Endpoints.USUARIOS.withId())
                .then()
                .log().ifValidationFails()
                .statusCode(statusCode)
                .body("message", equalTo(apiMessage));

        if (statusCode == HttpStatus.SC_BAD_REQUEST
                && ApiMessage.EXCLUSAO_USUARIO_IMPEDIDA.equals(apiMessage)) {

            Assertions.assertNotNull(
                    cartId,
                    "O ID do carrinho esperado não pode ser nulo"
            );

            response.body("idCarrinho", equalTo(cartId));
        }
    }
}
