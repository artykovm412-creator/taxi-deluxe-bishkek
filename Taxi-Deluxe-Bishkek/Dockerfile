FROM maven:3.9.11-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/dependency

FROM eclipse-temurin:17-jre
WORKDIR /app
ENV PORT=8080
ENV TAXI_DB=/data/taxi_deluxe.db
EXPOSE 8080
VOLUME ["/data"]
RUN mkdir -p /data
COPY --from=build /build/target/classes ./classes
COPY --from=build /build/target/dependency ./lib
CMD ["sh", "-c", "exec java -cp 'classes:lib/*' kg.deluxe.taxi.Main"]
