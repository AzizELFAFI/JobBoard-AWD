FROM eclipse-temurin:17-jre-jammy
ARG MODULE
WORKDIR /app
COPY microservices/${MODULE}/target/*.jar app.jar
RUN mkdir -p /app/data && chown -R 10001:10001 /app
USER 10001:10001
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
