package com.saucedemo.pages;

import com.microsoft.playwright.Page;

public class LoginPage {
    private final Page page;

    public LoginPage(Page page) { this.page = page; }

    public InventoryPage loginAs(String user, String password) {
        attemptLogin(user, password);
        return new InventoryPage(page);
    }

    public void attemptLogin(String user, String password) {
        page.getByPlaceholder("Username").fill(user);
        page.getByPlaceholder("Password").fill(password);
        page.locator("[data-test=login-button]").click();
    }

    public String errorMessage() {
        return page.locator("[data-test=error]").textContent();
    }
}
