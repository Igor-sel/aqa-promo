package org.aqa.promo.ui.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.aqa.promo.ui.components.Header;
import org.aqa.promo.ui.components.InventoryItem;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class InventoryPage extends BasePage {

    private final SelenideElement title = $(".title");
    private final ElementsCollection inventoryItems = $$(".inventory_item");
    private final Header header = new Header();

    @Override
    public SelenideElement rootElement() {
        return $(".inventory_container");
    }

    public InventoryPage shouldBeOpened() {
        title.shouldHave(text("Products"));
        return this;
    }

    public InventoryItem itemByName(String name) {
        SelenideElement root = inventoryItems.findBy(text(name));
        return new InventoryItem(root);
    }

    public InventoryPage addToCart(String productName) {
        itemByName(productName).addToCart();
        return this;
    }

    public String getCartCount() {
        return header.getCartCount();
    }

    public void openCart() {
        header.openCart();
    }
}
