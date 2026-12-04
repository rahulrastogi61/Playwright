package com.saucedemo.pages;

import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

public class CheckoutPage {
    private final Page page;

    public CheckoutPage(Page page) { this.page = page; }

    @Step("Fill checkout info: first='{first}', last='{last}', zip='{zip}'")
    public void fillInfo(String first, String last, String zip) {
        page.locator("[data-test=firstName]").fill(first);
        page.locator("[data-test=lastName]").fill(last);
        page.locator("[data-test=postalCode]").fill(zip);
        page.locator("[data-test=continue]").click();
    }

    @Step("Finish the order")
    public void finish() { page.locator("[data-test=finish]").click(); }

    @Step("Read order confirmation")
    public String confirmation() { return page.locator("[data-test=complete-header]").textContent(); }

    @Step("Read checkout error")
    public String error() { return page.locator("[data-test=error]").textContent(); }
}
