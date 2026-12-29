package org.aqa.promo.bdd.steps;

import io.cucumber.java.BeforeAll;
import org.aqa.promo.BaseApiTest;

public class CucumberHooks {

    @BeforeAll
    public static void setUpApiForCucumber() {
        BaseApiTest.setUpApi();
    }
}