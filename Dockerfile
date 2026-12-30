FROM eclipse-temurin:25-jre

WORKDIR /app

COPY target/api-*.jar /app/api.jar

# The app needs no write access and no privileges
USER 1000

EXPOSE 8080

CMD ["java", "-jar", "api.jar"]
