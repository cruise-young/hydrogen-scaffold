# syntax=docker/dockerfile:1.7

FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /workspace

COPY pom.xml ./
COPY .mvn ./.mvn
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -s .mvn/central-settings.xml \
      -Daether.connector.http.retryHandler.count=5 \
      -Dmaven.wagon.http.retryHandler.count=5 \
      -Dmaven.test.skip=true package
RUN find target -maxdepth 1 -type f -name '*.jar' ! -name '*.original' \
      -exec cp '{}' /workspace/app.jar ';'

FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app
COPY --from=builder /workspace/app.jar app.jar

USER spring:spring

EXPOSE 8080

ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
