# Build first: ./gradlew :server:fatJar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY build/libs/schaetzit-server.jar /app/server.jar
ENV PORT=8080
EXPOSE 8080
CMD ["java", "-jar", "/app/server.jar"]
