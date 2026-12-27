package org.aqa.promo.ui.pages;

import static com.codeborne.selenide.Selenide.$;

import com.codeborne.selenide.SelenideElement;

//public class CheckoutPage extends BasePage {
//    @Override public SelenideElement rootElement() { return $(".checkout_contents_container"); }
//    public CheckoutPage fillCustomerInfo(String first, String last, String zip) { ... }
//    public CheckoutPage continueToOverview() { ... }
//    public CheckoutPage finish() { ... }
//    public String getCompleteHeader() { ... }
//}



// И тест-флоу: login → add to cart → openCart → checkout → fill → finish → assert .complete-header содержит «Thank you for your order!».