FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
# removed separate resolve; do full build with robust HTTP settings
COPY src ./src
RUN mvn -B -e -DskipTests -U \
    -Dmaven.wagon.http.retryHandler.count=5 \
    -Dmaven.wagon.http.pool=false \
    -Dhttp.keepAlive=false \
    -Dmaven.wagon.httpconnectionManager.ttl=120 package spring-boot:repackage

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/forum-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java","-jar","app.jar"]
