# Build stage
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
 
# Install Maven (Alpine uses apk, not apt-get)
RUN apk add --no-cache maven
 
# Copy pom and source
COPY pom.xml .
COPY src ./src
 
# Build the jar, skip tests
RUN mvn package -DskipTests
 
# Run stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]