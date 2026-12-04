# Contributing

## Workflow
1. Branch from `main` (`feature/<short-name>` or `fix/<short-name>`); never commit to `main` directly.
2. Run the smoke suite locally before pushing: `./mvnw test -Psmoke` (needs `TEST_PASSWORD`, see README).
3. Open a pull request. CI runs the smoke tests on chromium; the full cross-browser suite runs on `main` and nightly.
4. Merge after review and a green build. Prefer squash merges with a clear message.

## Writing tests
- Extend `BaseTest`; it gives each test an isolated browser, context and `page` and makes parallel runs safe.
  Do not use static Playwright objects or share state between tests.
- Keep actions in page objects (`pages/`) and assertions in tests. Annotate page methods with `@Step`.
- Locate elements by `data-test` attribute or accessibility role. Avoid XPath and index-based CSS.
- Tag every test class `@Tag("regression")`; add `@Tag("smoke")` only to a few critical-path tests (keep smoke under ~5 minutes).
- Use `@ParameterizedTest` for data variations instead of copy-pasting tests.
- Read URLs, users and passwords through `Config`. Pass secrets as `Secret` so they never reach logs or reports.
- Add `@Epic` / `@Feature` so the Allure report stays organized.

## Debugging a failure
- CI: open the run's Allure report, or download the `traces-<browser>` artifact and open the zip at https://trace.playwright.dev.
- Local: `./mvnw test -Dtest=LoginTest -Dheadless=false`.
