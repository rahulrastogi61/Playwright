package com.saucedemo.base;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import java.nio.file.Paths;

/** One browser per test class, a fresh context/page per test (isolated sessions). */
public abstract class BaseTest {
    public static final String BASE_URL = "https://www.saucedemo.com/";
    public static final String USER = "standard_user";
    public static final String LOCKED_USER = "locked_out_user";
    public static final String PASSWORD = "secret_sauce";

    static Playwright playwright;
    static Browser browser;
    BrowserContext context;
    protected Page page;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        boolean headless = !"false".equalsIgnoreCase(System.getProperty("headless"));
        String name = System.getProperty("browser", "chromium");
        BrowserType type = switch (name) {
            case "firefox" -> playwright.firefox();
            case "webkit" -> playwright.webkit();
            default -> playwright.chromium();
        };
        browser = type.launch(new BrowserType.LaunchOptions().setHeadless(headless));
    }

    @AfterAll
    static void closeBrowser() {
        browser.close();
        playwright.close();
    }

    @BeforeEach
    void createContext() {
        context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1280, 720));
        context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        page = context.newPage();
        page.setDefaultTimeout(10_000);
        page.navigate(BASE_URL);
    }

    @AfterEach
    void closeContext(TestInfo info) {
        context.tracing().stop(new Tracing.StopOptions()
                .setPath(Paths.get("target/traces", info.getDisplayName().replaceAll("\\W+", "_") + ".zip")));
        context.close();
    }
}
