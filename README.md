# SauceDemo Playwright (Java) sample

Page-object based UI tests for https://www.saucedemo.com/ using Playwright for Java + JUnit 5.
Requires JDK 17+ and Maven.

## Configuration

Settings live in `src/test/resources/config/<env>.properties` (`dev`, `qa`, `staging`). Pick one with
`-Denv=staging` (default `qa`). Each key resolves as: `-D` system property > environment variable
(`TEST_` + upper-cased key, dots become underscores, e.g. `TEST_BASE_URL`) > the properties file.

The password is a secret and is **not** stored in the repo. Provide it before running:

    export TEST_PASSWORD=...       # bash;  PowerShell: $env:TEST_PASSWORD = "..."

In CI, map it from your secret store (GitHub Actions secret, Azure Key Vault, Vault agent, ...).
The public SauceDemo password is shown on https://www.saucedemo.com/.

## Run

    mvn test                       # headless chromium
    mvn test -Denv=staging         # choose environment
    mvn test -Dheadless=false      # watch the browser
    mvn test -Dbrowser=firefox     # or webkit
    mvn test -Dtest=LoginTest      # single class

The first run downloads browser binaries automatically. Traces for each test are saved to
`target/traces/*.zip`; open them at https://trace.playwright.dev.

## Layout

- `base/BaseTest` – browser/context lifecycle, tracing
- `pages/` – page objects (Login, Inventory, Cart, Checkout)
- `tests/` – login, inventory sorting, cart and checkout tests
