FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/ms2-profiling-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
