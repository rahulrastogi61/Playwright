package com.saucedemo.base;

import com.microsoft.playwright.*;
import com.saucedemo.config.Config;
import org.junit.jupiter.api.*;

import java.nio.file.Paths;

/**
 * Thread-safe base class: every test gets its own Playwright -> Browser -> Context -> Page chain,
 * held in ThreadLocals. Playwright objects are not thread-safe and must be used on the thread that
 * created them, so nothing is shared between tests running in parallel.
 */
public abstract class BaseTest {
    private static final ThreadLocal<Playwright> PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Page> PAGE = new ThreadLocal<>();

    /** The current test's page (JUnit creates a new instance per test, so this field is not shared). */
    protected Page page;

    @BeforeEach
    void setUpBrowser() {
        Playwright playwright = Playwright.create();
        PLAYWRIGHT.set(playwright);

        boolean headless = !"false".equalsIgnoreCase(System.getProperty("headless"));
        BrowserType type = switch (System.getProperty("browser", "chromium")) {
            case "firefox" -> playwright.firefox();
            case "webkit" -> playwright.webkit();
            default -> playwright.chromium();
        };
        Browser browser = type.launch(new BrowserType.LaunchOptions().setHeadless(headless));
        BROWSER.set(browser);

        BrowserContext context = browser.newContext(new Browser.NewContextOptions().setViewportSize(1280, 720));
        context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        CONTEXT.set(context);

        page = context.newPage();
        page.setDefaultTimeout(10_000);
        PAGE.set(page);
        page.navigate(Config.baseUrl());
    }

    @AfterEach
    void tearDownBrowser(TestInfo info) {
        try {
            // Class name is part of the file name so same-named tests in different classes can't collide.
            String name = info.getTestClass().map(Class::getSimpleName).orElse("") + "_"
                    + info.getDisplayName().replaceAll("\\W+", "_");
            CONTEXT.get().tracing().stop(new Tracing.StopOptions()
                    .setPath(Paths.get("target/traces", name + ".zip")));
        } finally {
            closeQuietly();
        }
    }

    private static void closeQuietly() {
        try {
            if (CONTEXT.get() != null) CONTEXT.get().close();
            if (BROWSER.get() != null) BROWSER.get().close();
            if (PLAYWRIGHT.get() != null) PLAYWRIGHT.get().close();
        } finally {
            PAGE.remove();
            CONTEXT.remove();
            BROWSER.remove();
            PLAYWRIGHT.remove();
        }
    }
}
