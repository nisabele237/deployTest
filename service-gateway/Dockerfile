FROM openjdk:17-ea-17-jdk-slim-buster

WORKDIR /usr/app


COPY target/*.jar app.jar

ENTRYPOINT ["java","-jar","app.jar"]