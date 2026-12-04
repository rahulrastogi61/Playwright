package com.saucedemo.pages;

import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

import java.util.List;

public class CartPage {
    private final Page page;

    public CartPage(Page page) { this.page = page; }

    @Step("Read item names in cart")
    public List<String> itemNames() { return page.locator("[data-test=inventory-item-name]").allTextContents(); }

    @Step("Remove '{productSlug}' from cart")
    public void remove(String productSlug) { page.locator("[data-test=remove-" + productSlug + "]").click(); }

    @Step("Proceed to checkout")
    public CheckoutPage checkout() {
        page.locator("[data-test=checkout]").click();
        return new CheckoutPage(page);
    }
}
