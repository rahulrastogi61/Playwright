package com.saucedemo.config;

/**
 * Wraps a sensitive value so it cannot leak through {@code toString()} into logs or Allure step
 * parameters (Allure records step arguments via toString, even for its "hidden"/"masked" modes).
 * Call {@link #reveal()} only at the point of use.
 */
public final class Secret {
    private final String value;

    public Secret(String value) { this.value = value; }

    public String reveal() { return value; }

    @Override
    public String toString() { return "********"; }
}
