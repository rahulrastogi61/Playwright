package com.saucedemo.pages;

import com.microsoft.playwright.Page;
import com.saucedemo.config.Secret;
import io.qameta.allure.Step;

public class LoginPage {
    private final Page page;

    public LoginPage(Page page) { this.page = page; }

    @Step("Log in as {user}")
    public InventoryPage loginAs(String user, Secret password) {
        attemptLogin(user, password);
        return new InventoryPage(page);
    }

    @Step("Attempt login as {user}")
    public void attemptLogin(String user, Secret password) {
        page.getByPlaceholder("Username").fill(user);
        page.getByPlaceholder("Password").fill(password.reveal());
        page.locator("[data-test=login-button]").click();
    }

    @Step("Read login error message")
    public String errorMessage() {
        return page.locator("[data-test=error]").textContent();
    }
}
