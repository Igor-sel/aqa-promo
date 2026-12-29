package org.aqa.promo.ui.components;

import com.codeborne.selenide.SelenideElement;
import static com.codeborne.selenide.Selenide.*;

public class Header {
    private final SelenideElement root = $(".header_container");

    public String getCartCount() {
        return root.$(".shopping_cart_badge").getText();
    }

    public void openCart() {
        root.$(".shopping_cart_link").click();
    }
}
