FROM openjdk:17-ea-17-jdk-slim-buster

WORKDIR /usr/app

# Copier n'importe quel .jar généré dans target/
COPY target/*.jar app.jar

ENTRYPOINT ["java","-jar","app.jar"]