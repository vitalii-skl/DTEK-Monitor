# ==============================================================================
# Stage 1: Build & extract Spring Boot JAR
# ==============================================================================
FROM eclipse-temurin:25-jdk-noble AS builder

WORKDIR /workspace

# Cache Maven wrapper and dependencies before copying source code
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src/ src/
RUN ./mvnw package -DskipTests -B

# Extract the fat JAR so lib/ and the app JAR sit in separate Docker layers
RUN java -Djarmode=tools -jar target/*.jar extract --destination /workspace/extracted


# ==============================================================================
# Stage 2: Runtime (Playwright Chromium + Headless Java2D)
# ==============================================================================
FROM eclipse-temurin:25-jre-noble AS runtime

ENV TZ=Europe/Kyiv \
    PLAYWRIGHT_BROWSERS_PATH=/ms-playwright \
    JAVA_OPTS="-Djava.awt.headless=true --enable-native-access=ALL-UNNAMED -XX:MaxRAMPercentage=75.0"

# Install fontconfig & FreeType for Java2D Font.createFont() / FontMetrics,
# plus curl/ca-certificates for container healthchecks and TLS
RUN apt-get update && apt-get install -y --no-install-recommends \
        ca-certificates \
        curl \
        fontconfig \
        fonts-dejavu-core \
        libfreetype6 \
        tzdata \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy extracted libraries first so Playwright install is cached unless dependencies change
COPY --from=builder /workspace/extracted/lib/ /app/lib/

# Install the exact Chromium version matching the Playwright JAR in pom.xml + OS deps
RUN java -cp "/app/lib/*" com.microsoft.playwright.CLI install --with-deps chromium \
    && chmod -R o+rX /ms-playwright \
    && rm -rf /var/lib/apt/lists/*

# Prevent Playwright.create() from running browser installation at runtime
ENV PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1

# Copy the thin application JAR last (rebuilds in seconds on code changes)
COPY --from=builder /workspace/extracted/*.jar /app/app.jar

# Run as non-root user
RUN useradd --system --create-home --uid 1001 appuser \
    && chown -R appuser:appuser /app

USER appuser

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
