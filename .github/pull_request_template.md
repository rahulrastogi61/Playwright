## What and why
<!-- What does this change, and what problem does it solve? -->

## How it was tested
<!-- e.g. `mvn test -Psmoke`, `mvn test -Denv=staging`; paste Allure/trace links for UI changes -->

## Checklist
- [ ] New tests carry `@Tag("regression")` (and `@Tag("smoke")` only if critical-path)
- [ ] Selectors use `data-test` attributes or roles, not brittle CSS/XPath
- [ ] No hardcoded URLs, users or secrets (use `Config` / `Secret`)
- [ ] Tests are independent and safe to run in parallel
- [ ] README/docs updated if behaviour or setup changed
