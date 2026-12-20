FROM eclipse-temurin:21-jre
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
COPY target/loans.jar loans.jar
ENV BIND_ADDRESS=0.0.0.0 PORT=8080
USER 10001:10001
ENTRYPOINT ["java","-jar","loans.jar"]
