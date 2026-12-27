# Image générique : un seul Dockerfile pour les 5 modules (argument MODULE).
#   docker build --build-arg MODULE=catalog-service -t markethub/catalog-service .
FROM maven:3.9-eclipse-temurin-17 AS build
ARG MODULE
WORKDIR /src
COPY . .
RUN mvn -q -B -pl ${MODULE} -DskipTests package \
 && cp ${MODULE}/target/${MODULE}-1.0.0.jar /app.jar

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]