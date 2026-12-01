# Build
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B dependency:go-offline || true
COPY src ./src
# Spotless e um portao de formatacao local/CI (sensivel a CRLF); nao faz parte do empacotamento.
RUN mvn -B -DskipTests -Dspotless.check.skip=true package

# Runtime
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
