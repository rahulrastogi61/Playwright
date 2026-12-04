# SauceDemo Playwright (Java) sample

Page-object based UI tests for https://www.saucedemo.com/ using Playwright for Java + JUnit 5.
Requires JDK 17+ and Maven.

## Run

    mvn test                       # headless chromium
    mvn test -Dheadless=false      # watch the browser
    mvn test -Dbrowser=firefox     # or webkit
    mvn test -Dtest=LoginTest      # single class

The first run downloads browser binaries automatically. Traces for each test are saved to
`target/traces/*.zip`; open them at https://trace.playwright.dev.

## Layout

- `base/BaseTest` – browser/context lifecycle, tracing
- `pages/` – page objects (Login, Inventory, Cart, Checkout)
- `tests/` – login, inventory sorting, cart and checkout tests
