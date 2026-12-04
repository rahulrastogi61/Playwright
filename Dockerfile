# Reproducible test runner. The image ships JDK, Maven, browsers and OS deps, so local == CI.
# Keep the tag in step with <playwright.version> in pom.xml.
FROM mcr.microsoft.com/playwright/java:v1.52.0-noble

WORKDIR /app

# Resolve dependencies first so this layer is cached until the pom changes.
COPY pom.xml ./
RUN mvn -B -ntp dependency:resolve dependency:resolve-plugins

COPY src ./src

# Browsers are already in the image; do not download again.
ENV PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1

# Pass TEST_PASSWORD at run time (never bake it into the image):
#   docker run --rm -e TEST_PASSWORD -v "$PWD/target:/app/target" saucedemo-tests -Psmoke -Denv=qa
ENTRYPOINT ["mvn", "-B", "-ntp", "test"]
