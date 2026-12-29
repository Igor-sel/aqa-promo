package org.aqa.promo.ui.components;

import com.codeborne.selenide.SelenideElement;
import static com.codeborne.selenide.Condition.*;

public class InventoryItem {
    private final SelenideElement root;

    public InventoryItem(SelenideElement root) {
        this.root = root;
    }

    public String getName() {
        return root.$(".inventory_item_name").getText();
    }

    public String getPrice() {
        return root.$(".inventory_item_price").getText();
    }

    public InventoryItem addToCart() {
        root.$("button").shouldBe(visible).click();
        return this;
    }

    public boolean isAdded() {
        return root.$("button").has(text("Remove"));
    }
}
