package org.aqa.promo.bdd.steps;

import io.cucumber.java.en.Given;
import org.aqa.promo.BaseApiTest;
import org.aqa.promo.constants.ApiEndpoint;
import org.aqa.promo.constants.HttpStatus;

import java.util.Map;

public class CommonSteps extends BaseApiTest {

    @Given("the API is available")
    public void theApiIsAvailable() {
        send(ApiEndpoint.GET_SUPPLIERS, Map.of(), null)
            .statusCode(HttpStatus.OK.getCode());
    }
}
