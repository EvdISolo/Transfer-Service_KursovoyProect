FROM eclipse-temurin:17-jdk-alpine AS builder

RUN apk add --no-cache maven

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests

# Сохраняем имя JAR файла
RUN find /app/target -name "*.jar" -exec basename {} \; > /app/jar-name.txt

FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="dev-team@example.com" \
      version="1.0.0" \
      description="Money Transfer Service"

WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
RUN mkdir -p /app/logs && chown -R spring:spring /app

# Копируем имя файла и сам JAR
COPY --from=builder /app/jar-name.txt .
COPY --from=builder /app/target/*.jar app.jar

USER spring

EXPOSE 8080

ENV JAVA_OPTS="-Xmx512m -Xms256m -XX:+UseG1GC -XX:MaxGCPauseMillis=200" \
    SPRING_PROFILES_ACTIVE=docker \
    TRANSFER_COMMISSION_RATE=0.01 \
    TRANSFER_MIN_AMOUNT=1.00 \
    TRANSFER_MAX_AMOUNT=1000000.00 \
    AUDIT_LOG_DIRECTORY=/app/logs \
    LOGGING_FILE_NAME=/app/logs/application.log

VOLUME ["/app/logs"]

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]