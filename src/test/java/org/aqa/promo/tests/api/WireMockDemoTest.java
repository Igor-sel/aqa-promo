package org.aqa.promo.tests.api;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@Tag("api")
public class WireMockDemoTest {

    private static final String PAYMENT_PATH = "/external/payment";
    private static final String UNKNOWN_PATH = "/external/unknown";
    private static final String SLOW_PATH = "/external/slow";

    private static final String ERROR_BODY = "{\"error\": \"Internal Server Error\"}";
    private static final String NOT_FOUND_BODY = "{\"error\": \"Not Found\"}";
    private static final String OK_BODY = "{\"status\": \"ok\"}";

    private static final long SLOW_DELAY_MS = 3000L;

    private WireMockServer wireMockServer;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(0);
        wireMockServer.start();
        baseUrl = "http://localhost:" + wireMockServer.port();
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    @DisplayName("WireMock: обработка 500 от внешнего сервиса")
    void shouldHandleExternalServiceError() {
        stubGet(PAYMENT_PATH, 500, ERROR_BODY);

        int statusCode = getStatus(PAYMENT_PATH);

        assertThat(statusCode).isEqualTo(500);
        wireMockServer.verify(getRequestedFor(urlEqualTo(PAYMENT_PATH)));
    }

    @Test
    @DisplayName("WireMock: обработка 404 от внешнего сервиса")
    void shouldHandleNotFound() {
        stubGet(UNKNOWN_PATH, 404, NOT_FOUND_BODY);

        int statusCode = getStatus(UNKNOWN_PATH);

        assertThat(statusCode).isEqualTo(404);
        wireMockServer.verify(getRequestedFor(urlEqualTo(UNKNOWN_PATH)));
    }

    @Test
    @DisplayName("WireMock: проверка таймаута внешнего сервиса")
    void shouldHandleTimeout() {
        stubGetWithDelay(SLOW_PATH, 200, OK_BODY, SLOW_DELAY_MS);

        long start = System.currentTimeMillis();
        int statusCode = getStatus(SLOW_PATH);
        long elapsed = System.currentTimeMillis() - start;

        assertThat(statusCode).isEqualTo(200);
        assertThat(elapsed).isGreaterThanOrEqualTo(SLOW_DELAY_MS);
    }

    // --- helpers ---

    private void stubGet(String path, int status, String body) {
        wireMockServer.stubFor(get(urlEqualTo(path))
            .willReturn(aResponse()
                .withStatus(status)
                .withHeader("Content-Type", "application/json")
                .withBody(body)));
    }

    private void stubGetWithDelay(String path, int status, String body, long delayMs) {
        wireMockServer.stubFor(get(urlEqualTo(path))
            .willReturn(aResponse()
                .withStatus(status)
                .withHeader("Content-Type", "application/json")
                .withBody(body)
                .withFixedDelay((int) delayMs)));
    }

    private int getStatus(String path) {
        return given()
            .baseUri(baseUrl)
            .when()
            .get(path)
            .then()
            .extract()
            .statusCode();
    }
}
