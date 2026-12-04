package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class LoginTest extends BaseTest {

    @Test
    void validLoginShowsProducts() {
        InventoryPage inventory = new LoginPage(page).loginAs(USER, PASSWORD);
        assertEquals("Products", inventory.title());
        assertEquals(6, inventory.itemCount());
    }

    @Test
    void lockedOutUserSeesError() {
        LoginPage login = new LoginPage(page);
        login.attemptLogin(LOCKED_USER, PASSWORD);
        assertTrue(login.errorMessage().contains("locked out"));
    }

    @Test
    void wrongPasswordSeesError() {
        LoginPage login = new LoginPage(page);
        login.attemptLogin(USER, "wrong");
        assertTrue(login.errorMessage().contains("do not match"));
    }

    @Test
    void logoutReturnsToLogin() {
        new LoginPage(page).loginAs(USER, PASSWORD).logout();
        assertThat(page.locator("[data-test=login-button]")).isVisible();
    }
}
