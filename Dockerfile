# Build mərhələsi
FROM eclipse-temurin:17-jdk AS builder

WORKDIR /app
COPY . .

# Gradle wrapper-a icazə ver
RUN chmod +x gradlew

# Executable JAR yarat
RUN ./gradlew clean bootJar -x test

# Run mərhələsi
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Build mərhələsindən JAR-ı köçür (wildcard ilə)
COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 9998

ENTRYPOINT ["java", "-jar", "app.jar"]