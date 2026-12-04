package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.Config;
import com.saucedemo.config.Secret;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@Epic("SauceDemo")
@Feature("Login")
@Tag("regression")
class LoginTest extends BaseTest {

    @Test
    @Tag("smoke")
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

    @ParameterizedTest(name = "user=''{0}'' password=''{1}'' -> {2}")
    @CsvSource(value = {
            "'',          anything,  Username is required",
            "someone,     '',        Password is required",
            "no_such_user, bad_pass, do not match"
    }, ignoreLeadingAndTrailingWhitespace = true)
    void invalidInputShowsValidationError(String user, String password, String expectedError) {
        LoginPage login = new LoginPage(page);
        login.attemptLogin(user, new Secret(password));
        assertTrue(login.errorMessage().contains(expectedError),
                "expected error containing '" + expectedError + "' but was: " + login.errorMessage());
    }

    @Test
    void logoutReturnsToLogin() {
        new LoginPage(page).loginAs(Config.standardUser(), Config.password()).logout();
        assertThat(page.locator("[data-test=login-button]")).isVisible();
    }
}
