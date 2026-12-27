package org.aqa.promo.bdd.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.aqa.promo.BaseApiTest;
import org.aqa.promo.constants.ApiEndpoint;
import org.aqa.promo.constants.HttpStatus;
import org.aqa.promo.models.PaymentDto;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class PaymentSteps extends BaseApiTest {

    private List<PaymentDto> payments;

    @When("I request payments with status {string}")
    public void iRequestPaymentsWithStatus(String status) {
        payments = send(ApiEndpoint.GET_PAYMENTS,
                Map.of(PaymentDto.FIELD_STATUS, "eq." + status),
                null)
            .statusCode(HttpStatus.OK.getCode())
            .extract()
            .jsonPath()
            .getList(".", PaymentDto.class);
    }

    @Then("all returned payments should have status {string}")
    public void allReturnedPaymentsShouldHaveStatus(String status) {
        assertThat(payments).allSatisfy(p -> assertThat(p.status()).isEqualTo(status));
    }

    @Then("the response should contain at least one payment")
    public void theResponseShouldContainAtLeastOnePayment() {
        assertThat(payments).isNotEmpty();
    }
}
