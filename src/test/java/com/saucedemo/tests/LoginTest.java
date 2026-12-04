package com.saucedemo.tests;

import com.saucedemo.config.Config;
import com.saucedemo.config.Secret;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@Epic("SauceDemo")
@Feature("Login")
class LoginTest extends BaseTest {

    @Test
    void validLoginShowsProducts() {
        InventoryPage inventory = new LoginPage(page).loginAs(Config.standardUser(), Config.password());
        assertEquals("Products", inventory.title());
        assertEquals(6, inventory.itemCount());
    }

    @Test
    void lockedOutUserSeesError() {
        LoginPage login = new LoginPage(page);
        login.attemptLogin(Config.lockedUser(), Config.password());
        assertTrue(login.errorMessage().contains("locked out"));
    }

    @Test
    void wrongPasswordSeesError() {
        LoginPage login = new LoginPage(page);
        login.attemptLogin(Config.standardUser(), new Secret("wrong"));
        assertTrue(login.errorMessage().contains("do not match"));
    }

    @Test
    void logoutReturnsToLogin() {
        new LoginPage(page).loginAs(Config.standardUser(), Config.password()).logout();
        assertThat(page.locator("[data-test=login-button]")).isVisible();
    }
}
