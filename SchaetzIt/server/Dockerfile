# Schätz it! Online-Server
# Vorher bauen:  ./gradlew :server:fatJar
# Dann:          docker compose up -d   (im Projektordner)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY build/libs/schaetzit-server.jar /app/server.jar
ENV PORT=8080
EXPOSE 8080
# Läuft nicht als root
RUN useradd --system --no-create-home schaetzit
USER schaetzit
HEALTHCHECK --interval=30s --timeout=5s --start-period=20s --retries=3 \
  CMD bash -c 'exec 3<>/dev/tcp/127.0.0.1/${PORT}' || exit 1
CMD ["java", "-jar", "/app/server.jar"]
