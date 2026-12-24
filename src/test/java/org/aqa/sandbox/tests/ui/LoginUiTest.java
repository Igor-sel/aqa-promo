package org.aqa.sandbox.tests.ui;

import org.aqa.sandbox.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class LoginUiTest extends BaseUiTest {

    @Test
    @DisplayName("Успешная авторизация стандартного пользователя на SauceDemo")
    void shouldLoginSuccessfully() {
        open("/");
        $("#user-name").setValue("standard_user");
        $("#password").setValue("secret_sauce");
        $("#login-button").click();

        $(".title").shouldBe(visible).shouldHave(text("Products"));
    }
}