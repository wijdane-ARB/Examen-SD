FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/config-service-1.0.0.jar app.jar
EXPOSE 8889
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
