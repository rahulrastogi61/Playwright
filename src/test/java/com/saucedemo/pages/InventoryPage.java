package com.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.List;

public class InventoryPage {
    private final Page page;

    public InventoryPage(Page page) { this.page = page; }

    public String title() { return page.locator("[data-test=title]").textContent(); }

    public int itemCount() { return page.locator("[data-test=inventory-item]").count(); }

    public List<String> itemNames() { return page.locator("[data-test=inventory-item-name]").allTextContents(); }

    public List<Double> itemPrices() {
        return page.locator("[data-test=inventory-item-price]").allTextContents().stream()
                .map(s -> Double.parseDouble(s.replace("$", ""))).toList();
    }

    public void sortBy(String value) { page.locator("[data-test=product-sort-container]").selectOption(value); }

    /** Adds a product by its visible name, e.g. "Sauce Labs Backpack". */
    public void addToCart(String productName) {
        page.locator("[data-test=inventory-item]")
                .filter(new Locator.FilterOptions().setHasText(productName))
                .getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Add to cart"))
                .click();
    }

    public String cartBadge() {
        Locator badge = page.locator("[data-test=shopping-cart-badge]");
        return badge.count() == 0 ? "0" : badge.textContent();
    }

    public CartPage openCart() {
        page.locator("[data-test=shopping-cart-link]").click();
        return new CartPage(page);
    }

    public void logout() {
        page.locator("#react-burger-menu-btn").click();
        page.locator("[data-test=logout-sidebar-link]").click();
    }
}
