package org.aqa.promo.tests.ui;

import org.aqa.promo.BaseUiTest;
import org.aqa.promo.ui.components.InventoryItem;
import org.aqa.promo.ui.pages.InventoryPage;
import org.aqa.promo.ui.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("ui")
public class LoginUiTest extends BaseUiTest {

    @Test
    @DisplayName("Успешная авторизация стандартного пользователя")
    void shouldLoginSuccessfully() {
        new LoginPage()
            .open()
            .loginAs("standard_user", "secret_sauce")
            .shouldBeOpened();
    }

    @Test
    @DisplayName("Авторизация заблокированного пользователя")
    void shouldShowErrorForLockedUser() {
        LoginPage loginPage = new LoginPage().open()
            .loginExpectingError("locked_out_user", "secret_sauce");

        assertThat(loginPage.getErrorMessage())
            .contains("Sorry, this user has been locked out");
    }

    @Test
    @DisplayName("Добавление товара в корзину через Page Component")
    void shouldAddProductToCart() {
        InventoryPage inventory = new LoginPage()
            .open()
            .loginAs("standard_user", "secret_sauce")
            .shouldBeOpened();

        InventoryItem backpack = inventory.itemByName("Sauce Labs Backpack");
        backpack.addToCart();

        assertThat(backpack.isAdded()).isTrue();
        assertThat(inventory.getCartCount()).isEqualTo("1");
    }
}
