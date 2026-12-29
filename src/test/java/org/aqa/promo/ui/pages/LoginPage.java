package org.aqa.promo.ui.pages;

import com.codeborne.selenide.SelenideElement;
import static com.codeborne.selenide.Selenide.*;
import static com.codeborne.selenide.Condition.*;

public class LoginPage extends BasePage {
    private final SelenideElement usernameField = $("#user-name");
    private final SelenideElement passwordField = $("#password");
    private final SelenideElement loginButton = $("#login-button");
    private final SelenideElement errorMessage = $("h3[data-test='error']");

    @Override
    public SelenideElement rootElement() {
        return $(".login_container");
    }

    public LoginPage open() {
        navigateTo("/");
        rootElement().shouldBe(visible);
        return this;
    }

    public InventoryPage loginAs(String username, String password) {
        usernameField.setValue(username);
        passwordField.setValue(password);
        loginButton.click();
        return new InventoryPage();
    }

    public LoginPage loginExpectingError(String username, String password) {
        usernameField.setValue(username);
        passwordField.setValue(password);
        loginButton.click();
        errorMessage.shouldBe(visible);
        return this;
    }

    public String getErrorMessage() {
        return errorMessage.getText();
    }
}
