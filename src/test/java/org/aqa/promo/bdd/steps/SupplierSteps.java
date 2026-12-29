package org.aqa.promo.bdd.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;
import org.aqa.promo.BaseApiTest;
import org.aqa.promo.asserts.CommonAssertions;
import org.aqa.promo.constants.ApiEndpoint;
import org.aqa.promo.constants.HttpStatus;
import org.aqa.promo.models.SupplierDto;
import org.aqa.promo.utils.DbClient;
import org.aqa.promo.utils.SqlQueries;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class SupplierSteps extends BaseApiTest {

    private SupplierDto createdSupplier;
    private List<SupplierDto> apiResponse;
    private int lastStatusCode;

    @When("I create a supplier with name {string} and country {string}")
    public void iCreateSupplier(String name, String country) {
        String uniqueInn = "88" + (System.currentTimeMillis() % 10000000);
        SupplierDto request = new SupplierDto(name, country, uniqueInn);

        SupplierDto[] created = sendWithHeaders(
                ApiEndpoint.CREATE_SUPPLIER,
                Map.of("Prefer", "return=representation"),
                request)
            .statusCode(HttpStatus.CREATED.getCode())
            .extract()
            .as(SupplierDto[].class);

        assertThat(created).hasSize(1);
        createdSupplier = created[0];
        assertThat(createdSupplier.id()).isNotNull();
    }

    @Then("the supplier should exist in the database")
    public void theSupplierShouldExistInDatabase() {
        Allure.step("Проверить наличие поставщика в БД", () -> {
            try (Connection conn = DbClient.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(SqlQueries.SELECT_SUPPLIER_BY_ID)) {
                pstmt.setInt(1, createdSupplier.id());
                try (ResultSet rs = pstmt.executeQuery()) {
                    assertThat(rs.next()).isTrue();
                    SupplierDto dbSupplier = SupplierDto.fromResultSet(rs);
                    CommonAssertions.assertSupplierEquals(dbSupplier, createdSupplier);
                }
            }
        });
    }

    @Then("the supplier should be retrievable via API")
    public void theSupplierShouldBeRetrievableViaApi() {
        apiResponse = send(ApiEndpoint.GET_SUPPLIERS,
                Map.of(SupplierDto.FIELD_ID, "eq." + createdSupplier.id()),
                null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", SupplierDto.class);

        assertThat(apiResponse).hasSize(1);
        assertThat(apiResponse.get(0).id()).isEqualTo(createdSupplier.id());

        // cleanup
        send(ApiEndpoint.DELETE_SUPPLIER,
                Map.of(SupplierDto.FIELD_ID, "eq." + createdSupplier.id()),
                null)
            .statusCode(HttpStatus.NO_CONTENT.getCode());
    }

    @When("I try to create a supplier with existing INN {string}")
    public void iTryToCreateSupplierWithExistingInn(String inn) {
        SupplierDto request = new SupplierDto("ООО Дубликат", "Россия", inn);

        lastStatusCode = sendWithHeaders(
            ApiEndpoint.CREATE_SUPPLIER,
            Map.of("Prefer", "return=representation"),
            request)
            .extract()
            .statusCode();
    }

    @Then("the API should respond with status {int}")
    public void theApiShouldRespondWithStatus(int expectedStatus) {
        assertThat(lastStatusCode).isEqualTo(expectedStatus);
    }
}
