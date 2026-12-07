FROM gradle:8.14-jdk17 AS build
WORKDIR /app
COPY --chown=gradle:gradle . .
RUN gradle --no-daemon test bootJar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
