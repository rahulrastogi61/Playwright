package com.saucedemo.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Central, environment-aware configuration.
 *
 * <p>Select the environment with {@code -Denv=dev|qa|staging} (default {@code qa}); values are loaded from
 * {@code config/<env>.properties} on the test classpath.
 *
 * <p>Each key is resolved in this order (first hit wins):
 * <ol>
 *   <li>JVM system property, e.g. {@code -Dbase.url=https://...}</li>
 *   <li>Environment variable: {@code TEST_} + key upper-cased with dots as underscores,
 *       e.g. {@code base.url} -> {@code TEST_BASE_URL}, {@code password} -> {@code TEST_PASSWORD}</li>
 *   <li>The environment's properties file</li>
 * </ol>
 *
 * <p>Secrets (the password) are deliberately NOT stored in the files: supply them through the environment
 * (CI secret store, vault agent, local shell) as {@code TEST_PASSWORD}.
 */
public final class Config {
    private static final String ENV = System.getProperty("env", "qa").toLowerCase();
    private static final Properties FILE = load(ENV);

    private Config() {}

    public static String env() { return ENV; }

    public static String baseUrl() { return required("base.url"); }

    public static String standardUser() { return required("user.standard"); }

    public static String lockedUser() { return required("user.locked"); }

    /** Secret: only ever read from -Dpassword or TEST_PASSWORD. */
    public static Secret password() { return new Secret(required("password")); }

    static String required(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) value = System.getenv(envName(key));
        if (isBlank(value)) value = FILE.getProperty(key);
        if (isBlank(value)) {
            throw new IllegalStateException("Missing config '" + key + "' for env '" + ENV
                    + "'. Set -D" + key + ", the " + envName(key) + " environment variable, or add it to config/"
                    + ENV + ".properties");
        }
        return value.trim();
    }

    static String envName(String key) {
        return "TEST_" + key.toUpperCase().replace('.', '_');
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    private static Properties load(String env) {
        String path = "config/" + env + ".properties";
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Unknown environment '" + env + "': " + path
                        + " not found on classpath (expected dev, qa or staging)");
            }
            Properties p = new Properties();
            p.load(in);
            return p;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }
}
