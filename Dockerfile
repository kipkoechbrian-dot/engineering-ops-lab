FROM maven:3.10.0-eclipse-temurin-27 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY ci-core/pom.xml ci-core/pom.xml
COPY ci-report/pom.xml ci-report/pom.xml
COPY ci-core/src ci-core/src
COPY ci-report/src ci-report/src
RUN mvn --batch-mode --no-transfer-progress clean verify

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/ci-report/target/ci-report.jar /app/ci-report.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/ci-report.jar"]
