# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
ARG GIT_SHA=unknown
ARG BUILD_NUMBER=local
COPY pom.xml .
RUN mvn dependency:go-offline -B -q
COPY src ./src
RUN mvn clean package -DskipTests -B -q

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -g 1001 spring && adduser -u 1001 -G spring -s /bin/sh -D spring && mkdir -p /app/data && chown -R spring:spring /app
COPY --from=build /app/target/sprint-assistant-*.jar app.jar
RUN chown spring:spring app.jar
USER spring:spring
ARG GIT_SHA=unknown
ARG BUILD_NUMBER=local
ARG BUILD_DATE=local
LABEL org.opencontainers.image.title="Sprintmate" \
      org.opencontainers.image.description="Explainable Jira sprint operations workspace" \
      org.opencontainers.image.revision="$GIT_SHA" \
      org.opencontainers.image.version="$BUILD_NUMBER"
LABEL org.opencontainers.image.created="$BUILD_DATE"
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENV JAVA_OPTS="-Xmx512m -Xms256m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
