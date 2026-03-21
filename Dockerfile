FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY app.jar app.jar

EXPOSE 9998

ENTRYPOINT ["java", "-jar", "app.jar"]
