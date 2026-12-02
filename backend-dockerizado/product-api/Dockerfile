# syntax=docker/dockerfile:1
FROM amazoncorretto:25 AS build
RUN dnf install -y findutils && dnf clean all
WORKDIR /workspace
COPY gradlew build.gradle.kts settings.gradle.kts ./
COPY gradle/ gradle/
COPY src/main/ src/main/
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon bootJar

FROM amazoncorretto:25-headless
WORKDIR /app
ENV JAVA_TOOL_OPTIONS="-Xmx256m -XX:+ExitOnOutOfMemoryError"
COPY --from=build --chown=10001:10001 /workspace/build/libs/product-api.jar /app/product-api.jar
ADD --chmod=0444 https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem /app/rds-ca.pem
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/product-api.jar"]
