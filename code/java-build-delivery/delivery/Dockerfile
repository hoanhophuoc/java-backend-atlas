# syntax=docker/dockerfile:1
# Build stage: extract Spring Boot layers from the bootJar built by Gradle.
FROM eclipse-temurin:27-jdk-resolute AS builder
WORKDIR /builder
ARG JAR_FILE=build/libs/java-build-delivery-0.1.0.jar
COPY ${JAR_FILE} application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

# Runtime stage: JRE only, non-root, read-only friendly, explicit heap headroom.
FROM eclipse-temurin:27-jre-resolute AS runtime
WORKDIR /application
RUN groupadd --system --gid 10001 app && useradd --system --uid 10001 --gid app --home-dir /application --no-create-home app
COPY --from=builder /builder/extracted/dependencies/ ./
COPY --from=builder /builder/extracted/spring-boot-loader/ ./
COPY --from=builder /builder/extracted/snapshot-dependencies/ ./
COPY --from=builder /builder/extracted/application/ ./
USER 10001:10001
EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "-jar", "application.jar"]
