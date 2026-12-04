package com.saucedemo.base;

import com.microsoft.playwright.*;
import com.saucedemo.config.Config;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Thread-safe base class: every test gets its own Playwright -> Browser -> Context -> Page chain,
 * held in ThreadLocals. Playwright objects are not thread-safe and must be used on the thread that
 * created them, so nothing is shared between tests running in parallel.
 *
 * <p>On failure a screenshot and the Playwright trace are attached to the Allure report; passing
 * tests discard their trace.
 */
@ExtendWith(BaseTest.FailureCapture.class)
public abstract class BaseTest {
    private static final ThreadLocal<Playwright> PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Page> PAGE = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> FAILED = ThreadLocal.withInitial(() -> false);

    /** The current test's page (JUnit creates a new instance per test, so this field is not shared). */
    protected Page page;

    @BeforeEach
    void setUpBrowser() {
        FAILED.set(false);
        Playwright playwright = Playwright.create();
        PLAYWRIGHT.set(playwright);

        boolean headless = !"false".equalsIgnoreCase(System.getProperty("headless"));
        String browserName = System.getProperty("browser", "chromium");
        Allure.parameter("browser", browserName); // keeps per-browser results distinct in history/trends
        BrowserType type = switch (browserName) {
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
        navigateWithRetry(page, Config.baseUrl());
    }

    /** The site occasionally drops connections under parallel load (net::ERR_*); retry a few times. */
    private static void navigateWithRetry(Page page, String url) {
        int attempts = 3;
        for (int i = 1; ; i++) {
            try {
                page.navigate(url);
                return;
            } catch (PlaywrightException e) {
                String msg = String.valueOf(e.getMessage());
                if (i >= attempts || !msg.contains("net::ERR_")) throw e;
                try {
                    Thread.sleep(1000L * i);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
            }
        }
    }

    @AfterEach
    void tearDownBrowser(TestInfo info) {
        try {
            Tracing tracing = CONTEXT.get().tracing();
            if (FAILED.get()) {
                // Class name is part of the file name so same-named tests in different classes can't collide.
                String name = info.getTestClass().map(Class::getSimpleName).orElse("") + "_"
                        + info.getDisplayName().replaceAll("\\W+", "_");
                Path trace = Paths.get("target/traces", name + ".zip");
                tracing.stop(new Tracing.StopOptions().setPath(trace));
                attachFile("Playwright trace (open at trace.playwright.dev)", "application/zip", "zip", trace);
            } else {
                tracing.stop(); // discard: traces are only kept for failures
            }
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
            FAILED.remove();
        }
    }

    private static void attachFile(String name, String type, String extension, Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            Allure.addAttachment(name, type, in, extension);
        } catch (Exception ignored) {
            // reporting must never mask the real test failure
        }
    }

    /** Runs while the page is still open: flags the failure and attaches a screenshot to Allure. */
    public static final class FailureCapture
            implements TestExecutionExceptionHandler, LifecycleMethodExecutionExceptionHandler {

        @Override
        public void handleTestExecutionException(ExtensionContext context, Throwable t) throws Throwable {
            onFailure();
            throw t;
        }

        @Override
        public void handleBeforeEachMethodExecutionException(ExtensionContext context, Throwable t) throws Throwable {
            onFailure();
            throw t;
        }

        private static void onFailure() {
            FAILED.set(true);
            Page page = PAGE.get();
            if (page == null) return;
            try {
                Allure.addAttachment("Screenshot on failure", "image/png",
                        new ByteArrayInputStream(page.screenshot()), "png");
            } catch (Exception ignored) {
                // page may already be closed/crashed
            }
        }
    }
}
