package org.aqa.promo;

import io.qameta.allure.Allure;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.aqa.promo.config.ConfigProvider;
import org.aqa.promo.constants.ApiEndpoint;
import org.junit.jupiter.api.BeforeAll;

import java.util.Map;

import static io.restassured.RestAssured.given;

public abstract class BaseApiTest {

    protected static RequestSpecification requestSpec;

    @BeforeAll
    public static void setUpApi() {
        ConfigProvider config = ConfigProvider.getInstance();
        RestAssured.baseURI = config.getApiBaseUrl();

        // Отключаем строгую проверку SSL (спасает при перехвате трафика антивирусом и на dev-стендах)
        RestAssured.useRelaxedHTTPSValidation();

        requestSpec = new RequestSpecBuilder()
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .addFilter(new AllureRestAssured())
            .build();

        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    // 1. Запрос с телом на дефолтный baseURI (POST / PUT / PATCH)
    protected ValidatableResponse send(ApiEndpoint endpoint, Object body) {
        return send(RestAssured.baseURI, endpoint, Map.of(), Map.of(), Map.of(), body);
    }

    // 2. Запрос с кастомными заголовками и телом (например, Prefer: return=representation для PostgREST)
    protected ValidatableResponse sendWithHeaders(ApiEndpoint endpoint, Map<String, String> headers, Object body) {
        return send(RestAssured.baseURI, endpoint, headers, Map.of(), Map.of(), body);
    }

    // 3. Запрос с query-параметрами (GET с фильтром или DELETE)
    protected ValidatableResponse send(ApiEndpoint endpoint, Map<String, ?> queryParams, Object body) {
        return send(RestAssured.baseURI, endpoint, Map.of(), Map.of(), queryParams, body);
    }

    // 4. Запрос с path- и query-параметрами на дефолтный baseURI
    protected ValidatableResponse send(ApiEndpoint endpoint, Map<String, ?> pathParams, Map<String, ?> queryParams, Object body) {
        return send(RestAssured.baseURI, endpoint, Map.of(), pathParams, queryParams, body);
    }

    // 5. Запрос на внешний baseUri (например, JSONPlaceholder)
    protected ValidatableResponse send(String baseUri, ApiEndpoint endpoint, Map<String, ?> pathParams, Map<String, ?> queryParams, Object body) {
        return send(baseUri, endpoint, Map.of(), pathParams, queryParams, body);
    }

    // 6. Главный универсальный метод отправки HTTP-запроса с логированием шага в Allure
    protected ValidatableResponse send(String baseUri,
        ApiEndpoint endpoint,
        Map<String, String> headers,
        Map<String, ?> pathParams,
        Map<String, ?> queryParams,
        Object body) {
        return Allure.step(endpoint.getStepTitle(), () -> {
            RequestSpecification spec = given()
                .spec(requestSpec)
                .baseUri(baseUri);

            if (headers != null && !headers.isEmpty()) {
                spec.headers(headers);
            }
            if (pathParams != null && !pathParams.isEmpty()) {
                spec.pathParams(pathParams);
            }
            if (queryParams != null && !queryParams.isEmpty()) {
                spec.queryParams(queryParams);
            }
            if (body != null) {
                spec.body(body);
            }

            return spec.when()
                .request(endpoint.getMethod(), endpoint.getPath())
                .then();
        });
    }
}
