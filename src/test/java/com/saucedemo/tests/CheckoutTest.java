package com.saucedemo.tests;

import com.saucedemo.config.Config;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Epic("SauceDemo")
@Feature("Cart and checkout")
@Tag("regression")
class CheckoutTest extends BaseTest {
    InventoryPage inventory;

    @BeforeEach
    void login() { inventory = new LoginPage(page).loginAs(Config.standardUser(), Config.password()); }

    @Test
    void addItemsUpdatesBadgeAndCart() {
        inventory.addToCart("Sauce Labs Backpack");
        inventory.addToCart("Sauce Labs Bike Light");
        assertEquals("2", inventory.cartBadge());
        assertEquals(List.of("Sauce Labs Backpack", "Sauce Labs Bike Light"), inventory.openCart().itemNames());
    }

    @Test
    void removeItemFromCart() {
        inventory.addToCart("Sauce Labs Backpack");
        CartPage cart = inventory.openCart();
        cart.remove("sauce-labs-backpack");
        assertTrue(cart.itemNames().isEmpty());
    }

    @Test
    @Tag("smoke")
    void endToEndPurchase() {
        inventory.addToCart("Sauce Labs Backpack");
        CheckoutPage checkout = inventory.openCart().checkout();
        checkout.fillInfo("Test", "User", "12345");
        checkout.finish();
        assertEquals("Thank you for your order!", checkout.confirmation());
    }

    @Test
    void checkoutRequiresFirstName() {
        inventory.addToCart("Sauce Labs Backpack");
        CheckoutPage checkout = inventory.openCart().checkout();
        checkout.fillInfo("", "User", "12345");
        assertTrue(checkout.error().contains("First Name is required"));
    }
}
