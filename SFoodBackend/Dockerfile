# Stage 1: Build application
FROM gradle:8.8-jdk21 AS builder
WORKDIR /app
COPY gradle gradle
COPY gradlew build.gradle settings.gradle ./
RUN gradle dependencies --no-daemon || true
COPY src src
RUN gradle bootJar --no-daemon -x test

# Stage 2: Runtime environment
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Tạo user pandafood, tạo sẵn thư mục logs và cấp quyền sở hữu /app
RUN addgroup -S pandafood && adduser -S pandafood -G pandafood \
    && mkdir -p /app/logs \
    && chown -R pandafood:pandafood /app

COPY --from=builder --chown=pandafood:pandafood /app/build/libs/*.jar app.jar

USER pandafood

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -Duser.timezone=Asia/Ho_Chi_Minh -XX:MaxRAMPercentage=70.0 -XX:+UseSerialGC -Djava.security.egd=file:/dev/./urandom -jar app.jar"]