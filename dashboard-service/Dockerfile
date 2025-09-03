FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# Pre-fetch dependencies with extra retries to mitigate flaky downloads in CI/containers
RUN mvn -B -U -DskipTests \
    -Dmaven.wagon.http.retryHandler.count=10 \
    -Dmaven.wagon.http.retryHandler.requestSentEnabled=true \
    -Dmaven.wagon.http.pool=false \
    -Dhttp.keepAlive=false \
    dependency:go-offline || true

COPY src ./src
# Build with robust HTTP settings and higher retry count
RUN mvn -B -e -DskipTests -U \
    -Dmaven.wagon.http.retryHandler.count=10 \
    -Dmaven.wagon.http.retryHandler.requestSentEnabled=true \
    -Dmaven.wagon.http.pool=false \
    -Dhttp.keepAlive=false \
    -Dmaven.wagon.httpconnectionManager.ttl=120 package spring-boot:repackage

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/dashboard-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java","-jar","app.jar"]
