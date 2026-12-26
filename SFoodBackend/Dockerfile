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

# Tối ưu RAM cho Render Free (512MB): giới hạn Heap + Metaspace + CodeCache + DirectMemory + tắt C2 JIT spike
ENV JAVA_OPTS="-Xms64m -Xmx192m -XX:MaxMetaspaceSize=144m -XX:ReservedCodeCacheSize=32m -XX:MaxDirectMemorySize=32m -Xss384k -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:MinHeapFreeRatio=10 -XX:MaxHeapFreeRatio=25 -XX:+ExitOnOutOfMemoryError -Dio.netty.allocator.type=unpooled -Dio.netty.noPreferDirect=true -Djava.awt.headless=true"

ENTRYPOINT ["sh", "-c", "exec java -Duser.timezone=Asia/Ho_Chi_Minh -Djava.security.egd=file:/dev/./urandom $JAVA_OPTS -jar app.jar"]