package com.automation.tests.integracao;

import com.automation.clients.CartClient;
import com.automation.clients.LoginClient;
import com.automation.clients.ProductClient;
import com.automation.clients.UserClient;
import com.automation.core.config.ApiConfig;
import com.automation.core.http.RequestFactory;
import com.automation.data.ProductDataFactory;
import com.automation.data.UserDataFactory;
import com.automation.models.request.CartItemRequest;
import com.automation.models.request.CartRequest;
import com.automation.models.request.LoginRequest;
import com.automation.models.response.CartResponse;
import com.automation.models.response.LoginResponse;
import com.automation.models.response.ProductCreateResponse;
import com.automation.models.response.UserResponse;
import com.automation.utils.ApiMessage;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.*;

import java.util.List;
@Tag("api")
@Tag("exercicio-02")
public class ExecicioCasa {

    private static UserResponse adminUser;
    private UserResponse user;
    private ProductCreateResponse product;
    private CartResponse userCart;

    private static final RequestFactory request = new RequestFactory(ApiConfig.load());
    private static final UserClient userClient = new UserClient(request);
    private static final LoginClient loginClient = new LoginClient(request);
    private static final ProductClient productClient = new ProductClient(request);
    private static final CartClient cartClient = new CartClient(request);

    @BeforeAll
    static void startTests() {
        adminUser = userClient.create(
                UserDataFactory.adminUser(),
                HttpStatus.SC_CREATED,
                ApiMessage.CADASTRO_SUCESSO
        );

        LoginResponse adminLogin = loginClient.login(
                HttpStatus.SC_OK,
                new LoginRequest(adminUser.email(), adminUser.password()),
                ApiMessage.LOGIN_SUCESSO
        );

        adminUser = new UserResponse(
                adminUser.id(),
                adminUser.nome(),
                adminUser.email(),
                adminUser.password(),
                adminUser.administrador(),
                adminLogin.token()
        );
    }

    @BeforeEach
    void setupTests() {
        user = userClient.create(
                UserDataFactory.adminUser(),
                HttpStatus.SC_CREATED,
                ApiMessage.CADASTRO_SUCESSO
        );

        LoginResponse userLogin = loginClient.login(
                HttpStatus.SC_OK,
                new LoginRequest(user.email(),user.password()),
                ApiMessage.LOGIN_SUCESSO
        );

        user = new UserResponse(
                user.id(),
                user.nome(),
                user.email(),
                user.password(),
                user.administrador(),
                userLogin.token()
        );

        product = productClient.create(
                ProductDataFactory.validProduct(),
                user.token(),
                HttpStatus.SC_CREATED,
                ApiMessage.CADASTRO_SUCESSO
        );

        var cart = new CartRequest(
                List.of(
                        new CartItemRequest(product.id(), 1)
                )
        );

        userCart = cartClient.createCart(
                cart,
                user.token(),
                HttpStatus.SC_CREATED,
                ApiMessage.CADASTRO_SUCESSO
        );

    }

    @AfterEach
    void cleanUpTest() {

        Assertions.assertAll(
                "Limpeza da massa de testes",

                () -> {
                    if (userCart != null
                            && userCart.id() != null
                            && user != null
                            && user.token() != null) {

                        cartClient.cancelBuy(
                                user.token(),
                                HttpStatus.SC_OK,
                                ApiMessage.CARRINHO_CANCELADO
                        );

                        userCart = null;
                    }
                },

                () -> {
                    if (product != null
                            && product.id() != null
                            && adminUser != null
                            && adminUser.token() != null) {

                        productClient.delete(
                                product.id(),
                                adminUser.token(),
                                HttpStatus.SC_OK,
                                ApiMessage.REGISTRO_EXCLUIDO_SUCESSO
                        );

                        product = null;
                    }
                },

                () -> {
                    if (user != null && user.id() != null) {

                        userClient.delete(
                                user.id(),
                                null,
                                HttpStatus.SC_OK,
                                ApiMessage.REGISTRO_EXCLUIDO_SUCESSO
                        );

                        user = null;
                    }
                }
        );
    }

    @AfterAll
    static void cleanUpClass() {

        if (adminUser != null && adminUser.id() != null) {

            userClient.delete(
                    adminUser.id(),
                    null,
                    HttpStatus.SC_OK,
                    ApiMessage.REGISTRO_EXCLUIDO_SUCESSO
            );

            adminUser = null;
        }
    }

    @Test
    @Tag("api-integration")
    @DisplayName("Não deve permitir apagar um usuário com carrinho atrelado a ele")
    void shouldNotDeleteUserWithCart() {
        userClient.delete(
                user.id(),
                userCart.id(),
                HttpStatus.SC_BAD_REQUEST,
                ApiMessage.EXCLUSAO_USUARIO_IMPEDIDA
        );
    }

    @Test
    @Tag("api-integration")
    @DisplayName("Deve permitir apagar um usuário após ter uma compra concluida")
    void shouldDeleteUserAfterCompleteCart() {
        cartClient.completeBuy(user.token(), HttpStatus.SC_OK, ApiMessage.REGISTRO_EXCLUIDO_SUCESSO);
        userCart = null;
        userClient.delete(user.id(), null, HttpStatus.SC_OK, ApiMessage.REGISTRO_EXCLUIDO_SUCESSO);
        user = null;
    }
}
