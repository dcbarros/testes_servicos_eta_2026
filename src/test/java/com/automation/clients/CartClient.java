package com.automation.clients;

import com.automation.core.auth.AuthStrategy;
import com.automation.models.request.CartRequest;
import com.automation.models.response.CartResponse;
import com.automation.utils.Endpoints;
import com.automation.core.http.RequestFactory;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;

import static org.hamcrest.Matchers.*;

public class CartClient {

    private final RequestFactory requests;

    public CartClient(RequestFactory requests) { this.requests = requests; }

    public CartResponse createCart(CartRequest payload, String token, Integer statusCode, String apiMessage) {
        var request = requests.request();

        AuthStrategy.bearer(token).apply(request);

        var response =  request
                .contentType(ContentType.JSON)
                .body(payload)
                .post(Endpoints.CARRINHOS.getEndpoint())
                .then()
                .statusCode(statusCode)
                .body("message", equalTo(apiMessage));

        if(statusCode == HttpStatus.SC_CREATED) {
            response.body("_id", not(blankOrNullString()));

            return new CartResponse(
                    response.extract().path("message"),
                    response.extract().path("_id")
            );
        }
        return new CartResponse(
                response.extract().path("message"),
                null
        );

    }

    public void completeBuy(String token, Integer statusCode, String apiMessage) {
        var request = requests.request();

        AuthStrategy.bearer(token).apply(request);

        request
                .delete(Endpoints.CONCLUIR_COMPRA.getEndpoint())
        .then()
                .statusCode(statusCode)
                .body("message", equalTo(apiMessage));
    }

    public void cancelBuy(String token, Integer statusCode, String apiMessage) {
        var request = requests.request();

        AuthStrategy.bearer(token).apply(request);

        request
                .delete(Endpoints.CANCELAR_COMPRA.getEndpoint())
        .then()
                .statusCode(statusCode)
                .body("message", equalTo(apiMessage));
    }
}
