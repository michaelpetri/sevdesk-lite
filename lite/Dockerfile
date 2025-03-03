FROM gradle:8.10-jdk21-alpine AS build

WORKDIR /app

COPY . .

RUN gradle build \
    -x test




FROM amazoncorretto:17-alpine3.20-jdk

RUN apk add --no-cache \
    # Required for healthcheck
    curl

COPY --from=build /app/build/libs/lite-0.0.1-SNAPSHOT.jar /app/app.jar

CMD ["java", "-jar", "/app/app.jar"]

HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
  CMD curl --fail http://127.0.0.1:8080/actuator/health || exit 1
