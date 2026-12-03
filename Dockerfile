FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app
COPY target/warehouse-java-api-0.1.0.jar app.jar
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]