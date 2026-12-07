FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
RUN mvn -B -ntp clean package

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
COPY --from=build /src/discovery-service/target/discovery-service-1.0.0-SNAPSHOT.jar discovery.jar
COPY --from=build /src/config-service/target/config-service-1.0.0-SNAPSHOT.jar config.jar
COPY --from=build /src/gateway-service/target/gateway-service-1.0.0-SNAPSHOT.jar gateway.jar
COPY --from=build /src/beneficiary-service/target/beneficiary-service-1.0.0-SNAPSHOT.jar beneficiary.jar
COPY --from=build /src/transfer-service/target/transfer-service-1.0.0-SNAPSHOT.jar transfer.jar
COPY --from=build /src/chat-bot-service/target/chat-bot-service-1.0.0-SNAPSHOT.jar chatbot.jar
ENTRYPOINT ["java","-Xmx384m","-jar"]
