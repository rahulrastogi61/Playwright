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

## Test selection and retries

Tests are tagged `@Tag("regression")` (all of them) and `@Tag("smoke")` (critical path, runs on PRs).

    ./mvnw test -Psmoke            # smoke only
    ./mvnw test -Pregression       # full regression
    ./mvnw test -Dretries=1        # re-run failures once (CI does this; flaky passes are reported as flakes)

`./mvnw` is the Maven wrapper, which pins Maven 3.9.9, so a local Maven install is optional.
The build also enforces JDK 17+.

## Docker

    docker build -t saucedemo-tests .
    docker run --rm -e TEST_PASSWORD -v "$PWD/target:/app/target" saucedemo-tests -Psmoke

Uses the official Playwright image, so browsers and OS dependencies match CI. See `CONTRIBUTING.md`
for conventions and the pull-request workflow.

## Reporting (Allure)

    mvn test allure:report         # run tests, build target/site/allure-maven-plugin/index.html
    mvn allure:serve               # build and open the report in a browser

The report shows each page-object action as a step (`@Step`), grouped by Epic/Feature. Failed tests
get a screenshot and the Playwright trace attached (open the zip at https://trace.playwright.dev);
passing tests keep no trace. Pass secrets to page objects as `Secret` so they print as `********`
(Allure records step arguments, even ones marked hidden/masked, as plain text in its result files).

## CI (GitHub Actions)

`.github/workflows/tests.yml` runs on every PR (chromium only), on push to `main` and nightly
(chromium + firefox + webkit), and manually with a choice of environment. After a non-PR run it
publishes the Allure report, with history and trends, to the `gh-pages` branch.

One-time setup in the GitHub repo:
1. Settings > Secrets and variables > Actions: add the secret `TEST_PASSWORD`.
2. After the first run on `main`: Settings > Pages > deploy from branch `gh-pages` / root.
   The report is then at `https://<owner>.github.io/<repo>/latest/`.

Secrets are not available to PRs from forks, so fork PRs will fail the login tests.

## Layout

- `base/BaseTest` – browser/context lifecycle, tracing
- `pages/` – page objects (Login, Inventory, Cart, Checkout)
- `tests/` – login, inventory sorting, cart and checkout tests
