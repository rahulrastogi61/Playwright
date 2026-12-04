package com.saucedemo.pages;

import com.microsoft.playwright.Page;

import java.util.List;

public class CartPage {
    private final Page page;

    public CartPage(Page page) { this.page = page; }

    public List<String> itemNames() { return page.locator("[data-test=inventory-item-name]").allTextContents(); }

    public void remove(String productSlug) { page.locator("[data-test=remove-" + productSlug + "]").click(); }

    public CheckoutPage checkout() {
        page.locator("[data-test=checkout]").click();
        return new CheckoutPage(page);
    }
}
