package com.saucedemo.tests;

import com.saucedemo.config.Config;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("SauceDemo")
@Feature("Inventory")
@Tag("regression")
class InventoryTest extends BaseTest {
    InventoryPage inventory;

    @BeforeEach
    void login() { inventory = new LoginPage(page).loginAs(Config.standardUser(), Config.password()); }

    @Test
    void sortByNameZtoA() {
        inventory.sortBy("za");
        List<String> expected = new ArrayList<>(inventory.itemNames());
        expected.sort(Collections.reverseOrder());
        assertEquals(expected, inventory.itemNames());
    }

    @Test
    @Tag("smoke")
    void sortByPriceLowToHigh() {
        inventory.sortBy("lohi");
        List<Double> expected = new ArrayList<>(inventory.itemPrices());
        Collections.sort(expected);
        assertEquals(expected, inventory.itemPrices());
    }
}
