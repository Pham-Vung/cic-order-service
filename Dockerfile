# ====== Build Stage ======
# Gradle 9.2.x (and Spring Boot 3.5) are only certified up to Java 23,
# so build with an LTS JDK to avoid unsupported-runtime errors.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copy wrapper + config trước để tận dụng cache dependency
COPY gradle ./gradle
COPY gradlew* .
COPY build.gradle .
COPY settings.gradle .

# Cấp quyền chạy cho gradlew và fix line endings (bắt buộc trong Linux)
RUN chmod +x gradlew && \
    sed -i 's/\r$//' gradlew || true

# Tải dependency trước (tăng cache)
RUN bash gradlew --no-daemon dependencies || true

# Copy source code vào sau
COPY src ./src

# Build JAR (bỏ test)
RUN bash gradlew clean bootJar -x test


# ====== Runtime Stage ======
FROM eclipse-temurin:21-jre
ENV TZ=Asia/Ho_Chi_Minh
WORKDIR /app

# Copy file jar từ build stage
COPY --from=build /app/build/libs/*.jar app.jar

# Expose application port
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
