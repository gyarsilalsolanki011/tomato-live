# =========================
# 1️⃣ Build Stage
# =========================
FROM maven:3.9.9-eclipse-temurin-17 AS build

#Set working Directory
WORKDIR /app

# Copy pom.xml first (for dependency caching)
COPY pom.xml .

# Download dependencies (cache layer)
RUN mvn dependency:go-offline

# Copy source code
COPY src ./src

# Build project
RUN mvn clean package -DskipTests

# =========================
# 2️⃣ Runtime Stage
# =========================
FROM eclipse-temurin:17-jre AS runtime

# Set working directly
WORKDIR /app

# Install netcat for wait-for script
RUN apt-get update \
    && apt-get install -y --no-install-recommends netcat-openbsd \
    && rm -rf /var/lib/apt/lists/*

#  Add wait-for script to handle service dependencies
COPY /docker/wait-for.sh /script/wait-for.sh

# Give execution permission
RUN chmod +x /script/wait-for.sh

# Copy jar from build stage
COPY --from=build /app/target/tomato-live-app.jar app.jar

# Expose port
EXPOSE 8080

# Run Jar file
ENTRYPOINT ["/script/wait-for.sh", "mysql-tomato", "java", "-jar", "app.jar"]
