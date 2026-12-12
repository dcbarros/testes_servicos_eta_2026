package com.automation.clients;

import com.automation.models.request.ProductRequest;
import com.automation.models.response.ProductCreateResponse;
import com.automation.models.response.ProductDeleteResponse;
import com.automation.utils.Endpoints;
import com.automation.core.auth.AuthStrategy;
import com.automation.core.http.RequestFactory;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;

import static org.hamcrest.Matchers.*;

public class ProductClient {

    private final RequestFactory requests;

    public ProductClient (RequestFactory request) {
        this.requests = request;
    }

    public ProductCreateResponse create(ProductRequest payload, String token, Integer statusCode, String apiMessage) {
        var request = requests.request();
        AuthStrategy.bearer(token).apply(request);

        var response = request
                .contentType(ContentType.JSON)
                .body(payload)
                .post(Endpoints.PRODUTOS.getEndpoint())
                .then()
                .statusCode(statusCode)
                .body("message", equalTo(apiMessage));

        if(HttpStatus.SC_CREATED == statusCode) {
            response.body("_id", not(blankOrNullString()));

            return new ProductCreateResponse(
                    response.extract().path("_id"),
                    payload.nome(),
                    payload.preco(),
                    payload.descricao(),
                    payload.quantidade()
            );
        }

        return new ProductCreateResponse(
                null,
                payload.nome(),
                payload.preco(),
                payload.descricao(),
                payload.quantidade()
        );
        }

    public ProductDeleteResponse delete(String id, String token, Integer statusCode, String apiMessage) {

        var request = requests.request();

        AuthStrategy.bearer(token).apply(request);

        var response = request
                .pathParam("id", id)
                .delete(Endpoints.PRODUTOS.withId())
                .then()
                .statusCode(statusCode)
                .body("message", equalTo(apiMessage));

        if(HttpStatus.SC_BAD_REQUEST == statusCode) {
            response
                    .body("idCarrinho", not(blankOrNullString()))
                    .body("idCarrinho", hasSize(greaterThan(0)));

            return new ProductDeleteResponse(
                    response.extract().path("message"),
                    response.extract().path("idCarrinho")
            );
        }

        return new ProductDeleteResponse(
                response.extract().path("message"),
                null
        );

    }
}
